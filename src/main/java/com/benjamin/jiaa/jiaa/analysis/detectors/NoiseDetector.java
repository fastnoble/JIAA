package com.benjamin.jiaa.jiaa.analysis.detectors;

import org.opencv.core.*;
import org.opencv.imgcodecs.Imgcodecs;
import org.opencv.imgproc.Imgproc;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class NoiseDetector {

    private static final Logger log = LoggerFactory.getLogger(NoiseDetector.class);
    private static boolean opencvAvailable = false;

    static {
        try {
            log.info("Loading OpenCV native library for NoiseDetector...");
            nu.pattern.OpenCV.loadLocally();
            opencvAvailable = true;
            log.info("OpenCV loaded successfully.");
        } catch (Exception | UnsatisfiedLinkError e) {
            opencvAvailable = false;
            log.warn("OpenCV native library is not available for NoiseDetector. Noise analysis will be skipped and the score will be forced to 0.0.", e);
        }
    }

    public Map<String, Object> analyze(File file) {
        log.info("Starting noise analysis for file: {}", file.getAbsolutePath());
        Map<String, Object> result = new HashMap<>();

        if (!opencvAvailable) {
            result.put("noiseScore", 0.0);
            result.put("noiseError", "OpenCV native library not available; NoiseDetector skipped and score set to 0.0.");
            return result;
        }

        try {
            // ---- Load image ----
            log.debug("Attempting to load image...");
            Mat image = Imgcodecs.imread(file.getAbsolutePath());

            if (image.empty()) {
                log.error("Failed to load image: {}", file.getAbsolutePath());
                result.put("noiseScore", 0.0);
                result.put("noiseError", "Could not load image");
                return result;
            }

            log.info("Image loaded successfully ({}x{}).", image.width(), image.height());

            // ---- Convert to grayscale ----
            log.debug("Converting image to grayscale...");
            Mat gray = new Mat();
            Imgproc.cvtColor(image, gray, Imgproc.COLOR_BGR2GRAY);

            // ---- Apply Laplacian operator ----
            log.debug("Applying Laplacian operator...");
            Mat laplacian = new Mat();
            Imgproc.Laplacian(gray, laplacian, CvType.CV_64F);

            // ---- Compute variance of Laplacian ----
            log.debug("Computing Laplacian variance...");
            MatOfDouble mean = new MatOfDouble();
            MatOfDouble stddev = new MatOfDouble();
            Core.meanStdDev(laplacian, mean, stddev);

            double variance = stddev.get(0, 0)[0] * stddev.get(0, 0)[0];
            log.info("Computed Laplacian variance: {}", variance);

            // ---- Normalize into 0–1 score ----
            double normalized = Math.min(variance / 1000.0, 1.0);
            double noiseScore = normalized;

            if (variance < 100) {
                log.warn("Very low noise variance (<100) — image may be AI-generated or heavily smoothed.");
            } else if (variance < 300) {
                log.info("Moderate noise variance — possible smoothing or editing.");
            } else {
                log.debug("High noise variance — image appears naturally sharp.");
            }

            result.put("noiseScore", noiseScore);
            result.put("laplacianVariance", variance);

            log.info("Noise analysis completed for {} with score {}", file.getName(), noiseScore);

        } catch (Exception e) {
            log.error("Noise analysis failed for file {}: {}", file.getAbsolutePath(), e.getMessage(), e);
            result.put("noiseScore", 0.0);
            result.put("noiseError", e.getMessage());
        }

        return result;
    }
}

