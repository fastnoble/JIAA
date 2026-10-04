package com.benjamin.jiaa.jiaa.analysis.detectors;

import org.junit.jupiter.api.Test;
import java.io.File;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class MetadataDetectorTest {

    @Test
    public void testMetadataDetectorRecognizesKnownSuspiciousEditorAndAiKeywords() {
        assertTrue(MetadataDetector.containsSuspiciousMetadataKeyword("Software", "Windows Photo Editor 10.0.10011.16384"));
        assertTrue(MetadataDetector.containsSuspiciousMetadataKeyword("Photoshop:History", ""));
        assertTrue(MetadataDetector.containsSuspiciousMetadataKeyword("Creator Tool", "Midjourney"));
        assertTrue(MetadataDetector.containsSuspiciousMetadataKeyword("Software", "Adobe Photoshop"));
    }

    @Test
    public void testMetadataDetectorReturnsValidScoreRange() throws Exception {
        File cleanImage = new File("src/test/resources/images/clean.jpg");

        MetadataDetector detector = new MetadataDetector();
        Map<String, Object> result = detector.analyze(cleanImage);

        assertNotNull(result, "Result map should not be null");
        assertTrue(result.containsKey("metadataScore"), "Result should contain metadataScore");

        double score = (double) result.get("metadataScore");

        // Score must always be clamped between 0 and 1
        assertTrue(score >= 0.0 && score <= 1.0, "Score must be between 0 and 1");
    }

    @Test
    public void testMetadataDetectorHandlesMissingOrEditedMetadata() throws Exception {
        File editedImage = new File("src/test/resources/images/edited.jpg");

        MetadataDetector detector = new MetadataDetector();
        Map<String, Object> result = detector.analyze(editedImage);

        assertNotNull(result, "Result map should not be null");
        assertTrue(result.containsKey("metadataScore"), "Result should contain metadataScore");

        double score = (double) result.get("metadataScore");

        // Score must always be clamped between 0 and 1
        assertTrue(score >= 0.0 && score <= 1.0, "Score must be between 0 and 1");
    }
}

