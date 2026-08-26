package com.benjamin.jiaa.jiaa.analysis.detectors;

import org.junit.jupiter.api.Test;
import java.io.File;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class NoiseDetectorTest {

    static {
        try {
            File dll = new File("src/test/resources/native/opencv_java470.dll");
            System.load(dll.getAbsolutePath());
        } catch (Exception e) {
            throw new RuntimeException("Failed to load OpenCV native library", e);
        }
    }

    @Test
    public void testNoiseScoreIsProduced() throws Exception {
        File cleanImage = new File("src/test/resources/images/clean.jpg");

        NoiseDetector detector = new NoiseDetector();
        Map<String, Object> result = detector.analyze(cleanImage);

        assertNotNull(result);
        assertTrue(result.containsKey("noiseScore"));

        double score = (double) result.get("noiseScore");
        assertTrue(score >= 0.0 && score <= 1.0);
    }

    @Test
    public void testEditedImageHasLowerNoiseScore() throws Exception {
        File editedImage = new File("src/test/resources/images/edited.jpg");

        NoiseDetector detector = new NoiseDetector();
        Map<String, Object> result = detector.analyze(editedImage);

        double score = (double) result.get("noiseScore");

        // With corrected logic:
        // Edited/smoothed image should have LOWER noiseScore (less natural variance)
        assertTrue(score < 0.8);
    }
}