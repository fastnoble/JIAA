package com.benjamin.jiaa.jiaa.analysis.detectors;

import org.opencv.core.*;
import org.opencv.imgcodecs.Imgcodecs;
import org.opencv.imgproc.Imgproc;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class ELADetector {

    private static final Logger log = LoggerFactory.getLogger(ELADetector.class);
    private static boolean opencvAvailable = false;

    static {
        try {
            log.info("Loading OpenCV native library for ELADetector...");
            nu.pattern.OpenCV.loadLocally();
            opencvAvailable = true;
            log.info("OpenCV loaded successfully.");
        } catch (Exception | UnsatisfiedLinkError e) {
            opencvAvailable = false;
            log.warn("OpenCV native library is not available for ELADetector. ELA will be skipped and the score will be forced to 0.0.", e);
        }
    }

    public Map<String, Object> analyze(File file) {
        log.info("Starting ELA analysis for file: {}", file.getAbsolutePath());
        Map<String, Object> result = new HashMap<>();

        if (!opencvAvailable) {
            result.put("elaPenalty", 0.0);
            result.put("elaError", "OpenCV native library not available; ELA skipped and penalty set to 0.0.");
            return result;
        }

        try {
            // ---- Load original image ----
            log.debug("Attempting to load original image...");
            Mat original = Imgcodecs.imread(file.getAbsolutePath());

            if (original.empty()) {
                log.error("Failed to load image: {}", file.getAbsolutePath());
                result.put("elaPenalty", 1.0);
                result.put("elaError", "Could not load image");
                return result;
            }
            log.info("Image loaded successfully ({}x{}).",
                    original.width(), original.height());

            // ---- Recompress at JPEG quality 90 ----
            log.debug("Recompressing image at JPEG quality 90...");
            File tempCompressed = File.createTempFile("ela", ".jpg");
            Imgcodecs.imwrite(tempCompressed.getAbsolutePath(), original,
                    new MatOfInt(Imgcodecs.IMWRITE_JPEG_QUALITY, 90));

            Mat recompressed = Imgcodecs.imread(tempCompressed.getAbsolutePath());
            log.debug("Recompressed image loaded.");

            // ---- Compute absolute difference ----
            log.debug("Computing absolute difference between original and recompressed...");
            Mat diff = new Mat();
            Core.absdiff(original, recompressed, diff);

            // ---- Convert to grayscale ----
            log.debug("Converting difference image to grayscale...");
            Mat gray = new Mat();
            Imgproc.cvtColor(diff, gray, Imgproc.COLOR_BGR2GRAY);

            // ---- Amplify differences (ELA effect) ----
            log.debug("Amplifying grayscale differences (ELA effect)...");
            Mat amplified = new Mat();
            gray.convertTo(amplified, -1, 10, 0);

            // ---- Compute mean difference ----
            Scalar meanScalar = Core.mean(amplified);
            double meanDiff = meanScalar.val[0];
            log.info("ELA mean difference computed: {}", meanDiff);

            double elaPenalty = 0.0;

            if (meanDiff >= 15.0) {
                elaPenalty = 0.6;
                log.warn("ELA penalty indicates potential editing or AI generation. elaPenalty={}, meanDiff={}", elaPenalty, meanDiff);
            } else if (meanDiff >= 10.0) {
                elaPenalty = 0.4;
                log.debug("ELA penalty indicates possible editing. elaPenalty={}, meanDiff={}", elaPenalty, meanDiff);
            } else {
                log.debug("ELA penalty below threshold. elaPenalty={}, meanDiff={}", elaPenalty, meanDiff);
            }

            result.put("elaPenalty", elaPenalty);
            result.put("elaMeanDiff", meanDiff);

            log.info("ELA analysis completed for file: {}", file.getName());

        } catch (Exception e) {
            log.error("ELA analysis failed for file {}: {}", file.getAbsolutePath(), e.getMessage(), e);
            result.put("elaPenalty", 0.0);
            result.put("elaError", e.getMessage());
        }

        return result;
    }
}
