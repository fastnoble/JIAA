package com.benjamin.jiaa.jiaa.analysis.detectors;

import org.opencv.core.*;
import org.opencv.imgcodecs.Imgcodecs;
import org.opencv.imgproc.Imgproc;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class ELADetector {

    static {
        nu.pattern.OpenCV.loadLocally(); // loads native OpenCV
    }

    public Map<String, Object> analyze(File file) {
        Map<String, Object> result = new HashMap<>();

        try {
            // ---- Load original image ----
            Mat original = Imgcodecs.imread(file.getAbsolutePath());
            if (original.empty()) {
                result.put("elaScore", 1.0);
                result.put("elaError", "Could not load image");
                return result;
            }

            // ---- Recompress at JPEG quality 90 ----
            File tempCompressed = File.createTempFile("ela", ".jpg");
            Imgcodecs.imwrite(tempCompressed.getAbsolutePath(), original,
                    new MatOfInt(Imgcodecs.IMWRITE_JPEG_QUALITY, 90));

            Mat recompressed = Imgcodecs.imread(tempCompressed.getAbsolutePath());

            // ---- Compute absolute difference ----
            Mat diff = new Mat();
            Core.absdiff(original, recompressed, diff);

            // ---- Convert to grayscale ----
            Mat gray = new Mat();
            Imgproc.cvtColor(diff, gray, Imgproc.COLOR_BGR2GRAY);

            // ---- Amplify differences (ELA effect) ----
            Mat amplified = new Mat();
            gray.convertTo(amplified, -1, 10, 0); // multiply pixel values by 10

            // ---- Compute mean difference ----
            Scalar meanScalar = Core.mean(amplified);
            double meanDiff = meanScalar.val[0];

            // ---- Normalize into 0–1 score ----
            // Typical ELA mean values:
            //   < 15 → likely authentic
            //   15–40 → suspicious
            //   > 40 → likely edited
            double elaScore = Math.min(meanDiff / 40.0, 1.0);

            result.put("elaScore", elaScore);
            result.put("elaMeanDiff", meanDiff);

        } catch (Exception e) {
            result.put("elaScore", 1.0);
            result.put("elaError", e.getMessage());
        }

        return result;
    }
}
