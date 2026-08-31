package com.benjamin.jiaa.jiaa.service;

import com.benjamin.jiaa.jiaa.model.AnalysisResult;
import com.benjamin.jiaa.jiaa.reasoning.ReasoningEngine;
import com.benjamin.jiaa.jiaa.analysis.detectors.ELADetector;
import com.benjamin.jiaa.jiaa.analysis.detectors.JPEGCompressionDetector;
import com.benjamin.jiaa.jiaa.analysis.detectors.MetadataDetector;
import com.benjamin.jiaa.jiaa.analysis.detectors.NoiseDetector;
import com.benjamin.jiaa.jiaa.exception.ImageReadException;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Map;

@Service
public class ImageAnalysisService {

    private final double METADATA_WEIGHT = 0.2;
    private final double ELA_WEIGHT = 0.0;
    private final double NOISE_WEIGHT = 0.6;
    private final double JPEG_WEIGHT = 0.2;

    private final MetadataDetector metadataDetector = new MetadataDetector();
    private final ELADetector elaDetector = new ELADetector();
    private final NoiseDetector noiseDetector = new NoiseDetector();
    private final JPEGCompressionDetector jpegCompressionDetector = new JPEGCompressionDetector();

    public AnalysisResult analyzeImage(MultipartFile file) {
        // Load image (you may use this later for ELA or noise detectors)
        BufferedImage img;
        try {
            img = ImageIO.read(file.getInputStream());
            if (img == null) {
                throw new IllegalArgumentException("Uploaded file is not a valid image");
            }
        } catch (Exception e) {
            throw new ImageReadException("Failed to read image from uploaded file", e);
        }
        

        // Convert MultipartFile → File (metadata-extractor requires a File)
        File tempFile;
        try{
            tempFile = File.createTempFile("upload", ".img");
            file.transferTo(tempFile);
        } catch (Exception e) {
            throw new RuntimeException("Failed to convert MultipartFile to File", e);
        }

        AnalysisResult result = new AnalysisResult();

        // ---- METADATA DETECTOR ----
        var metadataResult = metadataDetector.analyze(tempFile);

        // Store full metadata map
        result.setMetadata(metadataResult);

        // Store metadata score (pulled from the detector output)
        if (metadataResult.containsKey("metadataScore")) {
            result.setMetadataScore((double) metadataResult.get("metadataScore"));
        } else {
            result.setMetadataScore(1.0); // fallback if detector fails
        }

        // Call ELA detector
        Map<String, Object> elaResult = elaDetector.analyze(tempFile);
        result.setEla(elaResult);

        if (elaResult.containsKey("elaScore")) {
            result.setElaScore((double) elaResult.get("elaScore"));
        }
        // Call noise detector
        Map<String, Object> noiseResult = noiseDetector.analyze(tempFile);
        result.setNoise(noiseResult);

        if (noiseResult.containsKey("noiseScore")) {
            result.setNoiseScore((double) noiseResult.get("noiseScore"));
        }

        // Call JPEG compression detector
        Map<String, Object> jpegResult = jpegCompressionDetector.analyze(tempFile);
        result.setJpegResults(jpegResult);

        double jpegScore = 0.23; // default fallback
        if (jpegResult.containsKey("jpegScore")) {
            jpegScore = (double) jpegResult.get("jpegScore");
            result.setJpegScore(jpegScore);
        }

       // Compute authenticityScore once all detectors exist
       double finalScore = computeAuthenticityScore(result);
       result.setAuthenticityScore(finalScore);

       //Create English, easily understandable reasoning based on the scores and detector outputs
       String reasoning = ReasoningEngine.generateReasoning(result);
       result.setReasoning(reasoning);
       return result;
    }

    private double computeAuthenticityScore(AnalysisResult result) {
       double metadata = result.getMetadataScore();
       double ela = result.getElaScore();
       double noise = result.getNoiseScore();
       double jpeg = result.getJpegScore();

      return (metadata * METADATA_WEIGHT) +
            (ela * ELA_WEIGHT) +
            (noise * NOISE_WEIGHT) +
            (jpeg * JPEG_WEIGHT);
    }

}
