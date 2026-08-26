package com.benjamin.jiaa.jiaa.analysis.detectors;

import org.junit.jupiter.api.Test;
import java.io.File;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class MetadataDetectorTest {

    @Test
    public void testMetadataDetectorReturnsScore() throws Exception {
        File cleanImage = new File("src/test/resources/images/clean.jpg");

        MetadataDetector detector = new MetadataDetector();
        Map<String, Object> result = detector.analyze(cleanImage);

        assertNotNull(result);
        assertTrue(result.containsKey("metadataScore"));

        double score = (double) result.get("metadataScore");
        assertTrue(score >= 0.0 && score <= 1.0);
    }

    @Test
    public void testMetadataDetectorHandlesMissingMetadata() throws Exception {
        File editedImage = new File("src/test/resources/images/edited.jpg");

        MetadataDetector detector = new MetadataDetector();
        Map<String, Object> result = detector.analyze(editedImage);

        assertNotNull(result);
        assertTrue(result.containsKey("metadataScore"));

        double score = (double) result.get("metadataScore");
        assertTrue(score >= 0.0 && score <= 1.0);
    }
}
