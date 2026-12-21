package com.benjamin.jiaa.jiaa.analysis.detectors;

import org.junit.jupiter.api.Test;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.List;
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
    void recognizesEverySuspiciousKeywordAndHandlesNulls() {
        List<String> keywords = List.of(
                "windows photo editor", "adobe photoshop", "photo editor", "photoshop",
                "lightroom", "gimp", "pixelmator", "canva", "krita", "imagemagick",
                "paint.net", "affinity photo", "snapseed", "firefly", "midjourney",
                "stable diffusion", "dalle", "generative fill", "ai image",
                "ai generated", "generative ai");

        for (String keyword : keywords) {
            assertTrue(MetadataDetector.containsSuspiciousMetadataKeyword("Software", keyword));
        }

        assertTrue(MetadataDetector.containsSuspiciousMetadataKeyword("Creator Tool", null));
        assertTrue(MetadataDetector.containsSuspiciousMetadataKeyword(null, "History"));
        assertFalse(MetadataDetector.containsSuspiciousMetadataKeyword(null, null));
        assertFalse(MetadataDetector.containsSuspiciousMetadataKeyword("Software", "Camera"));
    }

    @Test
    void analyzesAValidGeneratedPng() throws Exception {
        File png = File.createTempFile("metadata-detector-test", ".png");
        png.deleteOnExit();
        BufferedImage image = new BufferedImage(8, 8, BufferedImage.TYPE_INT_RGB);
        ImageIO.write(image, "png", png);

        Map<String, Object> result = new MetadataDetector().analyze(png);

        assertTrue(result.containsKey("metadataScore"));
        assertTrue(result.containsKey("metadataTags"));
        assertTrue(result.containsKey("hasExif"));
        assertTrue(result.containsKey("hasCameraInfo"));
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

