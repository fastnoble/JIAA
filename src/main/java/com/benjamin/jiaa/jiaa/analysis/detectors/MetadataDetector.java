package com.benjamin.jiaa.jiaa.analysis.detectors;

import com.drew.imaging.ImageMetadataReader;
import com.drew.metadata.Metadata;
import com.drew.metadata.Directory;
import com.drew.metadata.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class MetadataDetector {

    private static final Logger log = LoggerFactory.getLogger(MetadataDetector.class);

    public static final double DEFAULT_METADATA_SCORE = 0.5;
    public static final double EDITING_INDICATOR_PENALTY = 0.6;

    public Map<String, Object> analyze(File imageFile) {
        log.info("Starting metadata analysis for file: {}", imageFile.getAbsolutePath());
        Map<String, Object> result = new HashMap<>();

        try {
            log.debug("Reading metadata using metadata-extractor...");
            Metadata metadata = ImageMetadataReader.readMetadata(imageFile);

            Map<String, String> tags = new HashMap<>();
            int editIndicators = 0;
            boolean hasExif = false;
            boolean hasCameraInfo = false;

            // ---- Iterate through metadata directories ----
            for (Directory directory : metadata.getDirectories()) {
                log.debug("Processing directory: {}", directory.getName());

                for (Tag tag : directory.getTags()) {
                    String tagName = tag.getTagName().toLowerCase();
                    String tagValue = tag.getDescription() != null
                            ? tag.getDescription().toLowerCase()
                            : "";

                    tags.put(tag.getTagName(), tag.getDescription());
                    log.trace("Tag found: {} = {}", tag.getTagName(), tag.getDescription());

                    // Detect EXIF presence
                    if (directory.getName().toLowerCase().contains("exif")) {
                        hasExif = true;
                    }

                    // Detect camera info
                    if (tagName.contains("model") || tagName.contains("make")) {
                        hasCameraInfo = true;
                        log.debug("Camera info detected: {} = {}", tagName, tagValue);
                    }

                    // Editing software detection
                    if (tagName.contains("software")) {
                        if (tagValue.contains("photoshop") ||
                            tagValue.contains("gimp") ||
                            tagValue.contains("lightroom") ||
                            tagValue.contains("pixelmator") ||
                            tagValue.contains("canva")) {

                            editIndicators++;
                            log.warn("Editing software detected: {}", tagValue);
                        }
                    }

                    // Modification indicators
                    if (tagName.contains("modify") || tagName.contains("edited")) {
                        editIndicators++;
                        log.warn("Modification indicator detected: {}", tagName);
                    }
                }
            }

            log.info("Metadata scan complete. EXIF={}, CameraInfo={}, EditIndicators={}",
                    hasExif, hasCameraInfo, editIndicators);

            // ---- Scoring logic ----
            double score = DEFAULT_METADATA_SCORE;

            if (hasCameraInfo) {
                score = 1.0;
                log.info("Strong authenticity signal: camera info present.");
            }

            if (editIndicators > 0) {
                double penalty = editIndicators * EDITING_INDICATOR_PENALTY;
                score = Math.max(0.0, score - penalty);
                log.warn("Editing indicators found ({}). Applying penalty: {}", editIndicators, penalty);
            }

            if (hasExif) {
                score = Math.min(1.0, score + 0.1);
                log.debug("Weak authenticity signal: EXIF present. Score boosted slightly.");
            }

            result.put("metadataTags", tags);
            result.put("metadataScore", score);
            result.put("editIndicators", editIndicators);
            result.put("hasExif", hasExif);
            result.put("hasCameraInfo", hasCameraInfo);

            log.info("Metadata analysis completed for {} with score {}", imageFile.getName(), score);

        } catch (Exception e) {
            log.error("Failed to read metadata for file {}: {}", imageFile.getAbsolutePath(), e.getMessage(), e);
            result.put("error", "Failed to read metadata: " + e.getMessage());
            result.put("metadataScore", 0.2);
        }

        return result;
    }
}

