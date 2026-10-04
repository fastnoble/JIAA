package com.benjamin.jiaa.jiaa.analysis.detectors;

import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class JPEGCompressionDetectorTest {

    private final JPEGCompressionDetector detector = new JPEGCompressionDetector();

    @Test
    void testAnalyzeValidJpeg() throws Exception {
        // Create a temporary JPEG file
        File testImage = File.createTempFile("jpeg-detector-test", ".jpg");
        testImage.deleteOnExit();

        BufferedImage img = new BufferedImage(10, 10, BufferedImage.TYPE_INT_RGB);
        ImageIO.write(img, "jpg", testImage);

        Map<String, Object> result = detector.analyze(testImage);

        assertNotNull(result, "Result map should not be null");
        assertTrue(result.containsKey("jpegScore"), "Result should contain jpegScore");
        assertTrue(result.containsKey("jpegFlags"), "Result should contain jpegFlags");

        double score = (double) result.get("jpegScore");
        assertTrue(score >= 0.0 && score <= 1.0, "jpegScore must be between 0 and 1");

        String flags = (String) result.get("jpegFlags");
        assertNotNull(flags);
        assertFalse(flags.trim().isEmpty(), "jpegFlags should not be empty");
    }

    @Test
    void testAnalyzeNonImageFile() throws Exception {
        // Create a temporary non-image file
        File fakeFile = File.createTempFile("jpeg-detector-not-image", ".txt");
        fakeFile.deleteOnExit();

        try (java.io.FileOutputStream out = new java.io.FileOutputStream(fakeFile)) {
            out.write("not an image".getBytes());
        }

        Map<String, Object> result = detector.analyze(fakeFile);

        assertNotNull(result);
        assertTrue(result.containsKey("jpegScore"));

        double score = (double) result.get("jpegScore");
        assertTrue(score == JPEGCompressionDetector.DEFAULT_CREDIBILITY_SCORE, "Non-image should produce a default score");
    }

    @Test
    void testAnalyzeMissingFile() {
        File missing = new File("this_file_does_not_exist_12345.jpg");

        Map<String, Object> result = detector.analyze(missing);

        assertNotNull(result);
        assertTrue(result.containsKey("jpegScore"));
        assertTrue(result.containsKey("jpegError"));

        double score = (double) result.get("jpegScore");
        assertEquals(JPEGCompressionDetector.DEFAULT_CREDIBILITY_SCORE, score, "Missing file should produce a default score");
    }
}

