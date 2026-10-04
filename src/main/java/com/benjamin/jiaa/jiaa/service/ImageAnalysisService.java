package com.benjamin.jiaa.jiaa.service;

import com.benjamin.jiaa.jiaa.analysis.detectors.ELADetector;
import com.benjamin.jiaa.jiaa.analysis.detectors.JPEGCompressionDetector;
import com.benjamin.jiaa.jiaa.analysis.detectors.MetadataDetector;
import com.benjamin.jiaa.jiaa.analysis.detectors.NoiseDetector;
import com.benjamin.jiaa.jiaa.exception.ImageReadException;
import com.benjamin.jiaa.jiaa.model.AnalysisResult;
import com.benjamin.jiaa.jiaa.reasoning.ReasoningEngine;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.nio.file.Files;
import java.util.Map;

@Service
public class ImageAnalysisService {

    private static final Logger log = LoggerFactory.getLogger(ImageAnalysisService.class);

    private final double METADATA_WEIGHT = 0.2;
    private final double ELA_WEIGHT = -1.0;
    private final double NOISE_WEIGHT = 0.6;
    private final double JPEG_WEIGHT = 0.2;

    private final MetadataDetector metadataDetector = new MetadataDetector();
    private final ELADetector elaDetector = new ELADetector();
    private final NoiseDetector noiseDetector = new NoiseDetector();
    private final JPEGCompressionDetector jpegCompressionDetector = new JPEGCompressionDetector();

    // ---------------------------------------------------------
    // REST ENTRY POINT (MultipartFile)
    // ---------------------------------------------------------
    public AnalysisResult analyzeImage(MultipartFile file) {
        log.info("Received image via REST API: original filename={}", file.getOriginalFilename());

        try {
            return analyzeBytes(file.getBytes());
        } catch (Exception e) {
            log.error("Failed to read image bytes from MultipartFile: {}", e.getMessage(), e);
            throw new ImageReadException("Failed to read image bytes", e);
        }
    }

    // ---------------------------------------------------------
    // KAFKA ENTRY POINT (byte[])
    // ---------------------------------------------------------
    public AnalysisResult analyzeBytes(byte[] bytes) {
        log.info("Starting image analysis from byte[] input (Kafka or REST). Byte length={}", bytes.length);

        // ---- Write bytes to temp file ----
        File tempFile;
        try {
            tempFile = File.createTempFile("upload", ".img");
            Files.write(tempFile.toPath(), bytes);
            log.debug("Temp file created at {}", tempFile.getAbsolutePath());
        } catch (Exception e) {
            log.error("Failed to write bytes to temp file: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to convert bytes to temp file", e);
        }

        // ---- Decode image ----
        BufferedImage img;
        try (FileInputStream in = new FileInputStream(tempFile)) {
            img = ImageIO.read(in);
            if (img == null) {
                log.error("ImageIO failed to decode image from temp file {}", tempFile.getAbsolutePath());
                throw new ImageReadException("Failed to decode image");
            }
            log.info("Image decoded successfully ({}x{}).", img.getWidth(), img.getHeight());
        } catch (Exception e) {
            log.error("Failed to decode image from bytes: {}", e.getMessage(), e);
            throw new ImageReadException("Failed to read image from bytes", e);
        }

        AnalysisResult result = new AnalysisResult();

        // ---- METADATA DETECTOR ----
        log.info("Running MetadataDetector...");
        Map<String, Object> metadataResult = metadataDetector.analyze(tempFile);
        result.setMetadata(metadataResult);

        double metadataScore = metadataResult.containsKey("metadataScore")
                ? (double) metadataResult.get("metadataScore")
                : 1.0;

        log.debug("Metadata score: {}", metadataScore);
        result.setMetadataScore(metadataScore);

        // ---- ELA DETECTOR ----
        log.info("Running ELADetector...");
        Map<String, Object> elaResult = elaDetector.analyze(tempFile);
        result.setEla(elaResult);

        if (elaResult.containsKey("elaPenalty")) {
            double elaPenalty = (double) elaResult.get("elaPenalty");
            log.debug("ELA penalty: {}", elaPenalty);

            if (elaPenalty > 0.2) {
                log.warn("ELA penalty indicates potential editing or AI generation: {}", elaPenalty);
            }

            result.setElaPenalty(elaPenalty);
        }

        // ---- NOISE DETECTOR ----
        log.info("Running NoiseDetector...");
        Map<String, Object> noiseResult = noiseDetector.analyze(tempFile);
        result.setNoise(noiseResult);

        if (noiseResult.containsKey("noiseScore")) {
            double noiseScore = (double) noiseResult.get("noiseScore");
            log.debug("Noise score: {}", noiseScore);

            if (noiseScore < 0.2) {
                log.warn("Noise score is very low — image may be AI-generated or heavily smoothed.");
            }

            result.setNoiseScore(noiseScore);
        }

        // ---- JPEG DETECTOR ----
        log.info("Running JPEGCompressionDetector...");
        Map<String, Object> jpegResult = jpegCompressionDetector.analyze(tempFile);
        result.setJpegResults(jpegResult);

        double jpegScore = jpegResult.containsKey("jpegScore")
                ? (double) jpegResult.get("jpegScore")
                : JPEGCompressionDetector.DEFAULT_CREDIBILITY_SCORE;

        log.debug("JPEG score: {}", jpegScore);
        result.setJpegScore(jpegScore);

        // ---- FINAL SCORE ----
        double finalScore = computeAuthenticityScore(result);
        log.info("Final authenticity score computed: {}", finalScore);
        result.setAuthenticityScore(finalScore);

        // ---- REASONING ----
        log.info("Generating reasoning summary...");
        String reasoning = ReasoningEngine.generateReasoning(result);
        result.setReasoning(reasoning);
        log.debug("Reasoning generated: {}", reasoning);

        log.info("Image analysis completed successfully.");
        return result;
    }

    private double computeAuthenticityScore(AnalysisResult result) {
        double score =
                (result.getMetadataScore() * METADATA_WEIGHT) +
                (result.getElaPenalty() * ELA_WEIGHT) +
                (result.getNoiseScore() * NOISE_WEIGHT) +
                (result.getJpegScore() * JPEG_WEIGHT);

        score = Math.max(0.0, score);

        log.debug("Weighted score breakdown: metadata={} elaPenalty={} noise={} jpeg={} => final={}",
                result.getMetadataScore(), result.getElaPenalty(),
                result.getNoiseScore(), result.getJpegScore(), score);

        return score;
    }

}