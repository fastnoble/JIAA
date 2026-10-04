package com.benjamin.jiaa.jiaa.analysis.detectors;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class ELADetectorTest {

    // These tests are intentionally disabled because the ELADetector loads the native OpenCV runtime
    // from the environment at class initialization. The repository does not carry the OpenCV native
    // binary, and a downloaded checkout can therefore fail when a developer or CI runner tries to
    // instantiate the detector. The tests are kept as examples of the detector contract only.
    @Disabled("Disabled because the OpenCV native library is excluded from the repository to keep the GitHub footprint small; downloading the repo without that library causes the test environment to fail before the logic executes.")
    @Test
    public void testELAProducesScore() throws Exception {
        File cleanImage = new File("src/test/resources/images/clean.jpg");

        ELADetector detector = new ELADetector();
        Map<String, Object> result = detector.analyze(cleanImage);

        assertNotNull(result);
        assertTrue(result.containsKey("elaPenalty"));
        assertTrue(result.containsKey("elaMeanDiff"));

        // The detector normalizes the computed mean difference into three levels:
        // 0.0 for low suspicion, 0.4 for possible editing, and 0.6 for likely editing/AI generation.
        double score = (double) result.get("elaPenalty");
        assertTrue(score == 0.0 || score == 0.4 || score == 0.6);
    }

    @Disabled("Disabled because the OpenCV native library is excluded from the repository to keep the GitHub footprint small; downloading the repo without that library causes the test environment to fail before the logic executes.")
    @Test
    public void testELAFlagsEditedImage() throws Exception {
        File editedImage = new File("src/test/resources/images/edited.jpg");

        ELADetector detector = new ELADetector();
        Map<String, Object> result = detector.analyze(editedImage);

        assertNotNull(result);
        assertTrue(result.containsKey("elaPenalty"));
        assertTrue(result.containsKey("elaMeanDiff"));

        // The edited-image path should land in the suspicious range, which now maps to
        // 0.4 or 0.6 depending on the absolute difference signal observed.
        double score = (double) result.get("elaPenalty");
        assertTrue(score == 0.4 || score == 0.6);
    }

    @Test
    public void testELASkipsGracefullyWhenOpenCVNativeLibraryIsMissing() throws Exception {
        ELADetector detector = new ELADetector();

        Field field = ELADetector.class.getDeclaredField("opencvAvailable");
        field.setAccessible(true);
        field.setBoolean(null, false);

        Map<String, Object> result = detector.analyze(new File("src/test/resources/images/clean.jpg"));

        assertNotNull(result);
        assertEquals(0.0, (double) result.get("elaPenalty"));
        assertTrue(result.get("elaError") instanceof String);
        assertTrue(((String) result.get("elaError")).contains("OpenCV native library not available"));
    }
}
