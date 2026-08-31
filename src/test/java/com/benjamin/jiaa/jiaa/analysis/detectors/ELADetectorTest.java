package com.benjamin.jiaa.jiaa.analysis.detectors;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.opencv.core.Core;

import java.io.File;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class ELADetectorTest {

    static {
        File dll = new File("src/test/resources/native/opencv_java470.dll");
        System.load(dll.getAbsolutePath());
    }

    @Disabled
    @Test
    public void testELAProducesScore() throws Exception {
        File cleanImage = new File("src/test/resources/images/clean.jpg");

        ELADetector detector = new ELADetector();
        Map<String, Object> result = detector.analyze(cleanImage);

        assertNotNull(result);
        assertTrue(result.containsKey("elaScore"));

        double score = (double) result.get("elaScore");
        assertTrue(score >= 0.0 && score <= 1.0);
    }

    @Disabled
    @Test
    public void testELAFlagsEditedImage() throws Exception {
        File editedImage = new File("src/test/resources/images/edited.jpg");

        ELADetector detector = new ELADetector();
        Map<String, Object> result = detector.analyze(editedImage);

        double score = (double) result.get("elaScore");

        // Expect edited image to have higher ELA score
        assertTrue(score > 0.2);
    }
}
