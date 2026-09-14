package com.benjamin.jiaa.jiaa.analysis.detectors;

import com.drew.imaging.ImageMetadataReader;
import com.drew.metadata.Metadata;
import com.drew.metadata.jpeg.JpegDirectory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class JPEGCompressionDetector {

    private static final Logger log = LoggerFactory.getLogger(JPEGCompressionDetector.class);

    public static final double DEFAULT_CREDIBILITY_SCORE = 0.5; // Default score for non-image or unreadable files

    /**
     * Analyze JPEG compression characteristics and estimate a credibility score.
     */
    public Map<String, Object> analyze(File file) {
        log.info("Starting JPEG compression analysis for file: {}", file.getAbsolutePath());
        Map<String, Object> result = new HashMap<>();

        try {
            // ---- Load image to get dimensions ----
            log.debug("Attempting to load image via ImageIO...");
            BufferedImage img = ImageIO.read(file);

            if (img == null) {
                log.error("Failed to load image as BufferedImage: {}", file.getAbsolutePath());
                result.put("jpegScore", DEFAULT_CREDIBILITY_SCORE);
                result.put("jpegError", "Could not load image as BufferedImage");
                return result;
            }

            int width = img.getWidth();
            int height = img.getHeight();
            long fileSizeBytes = file.length();

            log.info("Image loaded successfully ({}x{}, {} bytes).", width, height, fileSizeBytes);

            // ---- Read metadata ----
            log.debug("Reading JPEG metadata using metadata-extractor...");
            Metadata metadata = ImageMetadataReader.readMetadata(file);
            JpegDirectory jpegDir = metadata.getFirstDirectoryOfType(JpegDirectory.class);

            boolean isJpeg = (jpegDir != null);
            result.put("jpegIsJpeg", isJpeg);

            StringBuilder flags = new StringBuilder();
            double credibilityScore = 0.0;

            if (!isJpeg) {
                log.warn("No JPEG directory found — file may be non-JPEG or metadata stripped.");
                credibilityScore += DEFAULT_CREDIBILITY_SCORE;
                flags.append("No JPEG directory found; possibly non-JPEG or stripped metadata; ");

                result.put("jpegScore", credibilityScore);
                result.put("jpegFlags", flags.toString());

                log.info("JPEG analysis completed (non-JPEG or missing metadata).");
                return result;
            } else {
                log.debug("JPEG directory found — metadata present.");
                flags.append("JPEG directory present; ");
            }

            // ---- File size vs resolution heuristic ----
            double megapixels = (width * height) / 1_000_000.0;
            double bytesPerMP = megapixels > 0 ? (fileSizeBytes / megapixels) : fileSizeBytes;

            result.put("jpegBytesPerMegapixel", bytesPerMP);
            log.debug("Computed bytes-per-megapixel: {} (megapixels: {})", bytesPerMP, megapixels);

            // ---- Compression credibility heuristics ----
            if (bytesPerMP < 200_000) {
                log.warn("Very small bytes-per-megapixel (<200k) — heavy recompression likely.");
                credibilityScore += 0.0;
                flags.append("Very small file size for resolution (possible heavy recompression or multiple exports); ");
            } else if (bytesPerMP < 400_000) {
                log.info("Moderate compression detected — slightly suspicious but often legitimate.");
                credibilityScore += 0.75;
                flags.append("Small file size for resolution (moderate compression), slightly suspicious, but most likely legitimate; ");
            } else {
                log.debug("File size appropriate for resolution — likely authentic.");
                flags.append("File size reasonable for resolution; ");
                credibilityScore += 1.0;
            }

            // ---- Clamp score to [0,1] ----
            credibilityScore = Math.max(0.0, Math.min(1.0, credibilityScore));

            result.put("jpegScore", credibilityScore);
            result.put("jpegFlags", flags.toString());

            log.info("JPEG compression analysis completed for file {} with score {}", file.getName(), credibilityScore);

        } catch (Exception e) {
            log.error("JPEG analysis failed for file {}: {}", file.getAbsolutePath(), e.getMessage(), e);
            result.put("jpegScore", DEFAULT_CREDIBILITY_SCORE);
            result.put("jpegError", e.getMessage());
        }

        return result;
    }
}
