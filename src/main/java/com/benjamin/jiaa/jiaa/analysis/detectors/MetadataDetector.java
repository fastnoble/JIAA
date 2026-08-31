package com.benjamin.jiaa.jiaa.analysis.detectors;

import com.drew.imaging.ImageMetadataReader;
import com.drew.metadata.Metadata;
import com.drew.metadata.Directory;
import com.drew.metadata.Tag;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class MetadataDetector {
    public static final double DEFAULT_METADATA_SCORE = 0.5; // Default score for non-image or unreadable files
    public static final double EDITING_INDICATOR_PENALTY = 0.6; // Penalty for each editing indicator found

    public Map<String, Object> analyze(File imageFile) {
        Map<String, Object> result = new HashMap<>();

        try {
            Metadata metadata = ImageMetadataReader.readMetadata(imageFile);

            Map<String, String> tags = new HashMap<>();
            int editIndicators = 0;
            boolean hasExif = false;
            boolean hasCameraInfo = false;

            for (Directory directory : metadata.getDirectories()) {
                for (Tag tag : directory.getTags()) {

                    String tagName = tag.getTagName().toLowerCase();
                    String tagValue = tag.getDescription() != null
                            ? tag.getDescription().toLowerCase()
                            : "";

                    tags.put(tag.getTagName(), tag.getDescription());

                    // Detect EXIF presence
                    if (directory.getName().toLowerCase().contains("exif")) {
                        hasExif = true;
                    }

                    // Detect camera info
                    if (tagName.contains("model") || tagName.contains("make")) {
                        hasCameraInfo = true;
                    }

                    // Editing software detection
                    if (tagName.contains("software")) {
                        if (tagValue.contains("photoshop") ||
                            tagValue.contains("gimp") ||
                            tagValue.contains("lightroom") ||
                            tagValue.contains("pixelmator") ||
                            tagValue.contains("canva")) {
                            editIndicators++;
                        }
                    }

                    // Modification indicators
                    if (tagName.contains("modify") || tagName.contains("edited")) {
                        editIndicators++;
                    }
                }
            }

            // Scoring logic:
            // - Missing EXIF is NOT suspicious (common in real photos)
            // - Camera info is a strong authenticity signal
            // - Editing software increases suspicion
            double score = DEFAULT_METADATA_SCORE;
            if (hasCameraInfo) {
                score = 1.0; // strong authenticity signal
            } 
            if (editIndicators > 0) {
                score = Math.max(0.0, score - (editIndicators * EDITING_INDICATOR_PENALTY)); // editing detected
            }
            if (hasExif) {
                score = Math.min(1.0, score + .1); // editing detected // weak authenticity signal
            }
            
            // if (editIndicators > 0) {
            //     score = Math.min(1.0, 0.3 + (editIndicators * 0.2)); // editing detected
            // } else if (hasCameraInfo) {
            //     score = 0.0; // strong authenticity signal
            // } else if (hasExif) {
            //     score = 0.1; // weak authenticity signal
            // } else {
            //     score = 0.2; // neutral — not suspicious
            // }

            result.put("metadataTags", tags);
            result.put("metadataScore", score);
            result.put("editIndicators", editIndicators);
            result.put("hasExif", hasExif);
            result.put("hasCameraInfo", hasCameraInfo);

        } catch (Exception e) {
            // If metadata can't be read, treat as neutral (not suspicious)
            result.put("error", "Failed to read metadata: " + e.getMessage());
            result.put("metadataScore", 0.2);
        }

        return result;
    }
}

