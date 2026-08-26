package com.benjamin.jiaa.jiaa.analysis.detectors;

import org.opencv.core.*;
import org.opencv.imgcodecs.Imgcodecs;
import org.opencv.imgproc.Imgproc;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class NoiseDetector {

    static {
        nu.pattern.OpenCV.loadLocally();
    }

    public Map<String, Object> analyze(File file) {
        Map<String, Object> result = new HashMap<>();

        try {
            // ---- Load image ----
            Mat image = Imgcodecs.imread(file.getAbsolutePath());
            if (image.empty()) {
                result.put("noiseScore", 0.0); // suspicious if unreadable
                result.put("noiseError", "Could not load image");
                return result;
            }

            // ---- Convert to grayscale ----
            Mat gray = new Mat();
            Imgproc.cvtColor(image, gray, Imgproc.COLOR_BGR2GRAY);

            // ---- Apply Laplacian operator ----
            Mat laplacian = new Mat();
            Imgproc.Laplacian(gray, laplacian, CvType.CV_64F);

            // ---- Compute variance of Laplacian ----
            MatOfDouble mean = new MatOfDouble();
            MatOfDouble stddev = new MatOfDouble();
            Core.meanStdDev(laplacian, mean, stddev);

            double variance = stddev.get(0, 0)[0] * stddev.get(0, 0)[0];

            // ---- Normalize into 0–1 score ----
            // High variance = sharp, natural → authentic
            // Low variance = smooth, uniform → suspicious / AI
            double normalized = Math.min(variance / 1000.0, 1.0);
            double noiseScore = normalized;

            result.put("noiseScore", noiseScore);
            result.put("laplacianVariance", variance);

        } catch (Exception e) {
            result.put("noiseScore", 0.0); // suspicious if error
            result.put("noiseError", e.getMessage());
        }

        return result;
    }
}

