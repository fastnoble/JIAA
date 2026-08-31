package com.benjamin.jiaa.jiaa.analysis.detectors;

import com.drew.imaging.ImageMetadataReader;
import com.drew.metadata.Metadata;
import com.drew.metadata.jpeg.JpegDirectory;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class JPEGCompressionDetector {

    public static final double DEFAULT_CREDIBILITY_SCORE = 0.5; // Default score for non-image or unreadable files

    /**
     * Analyze JPEG compression characteristics and estimate a credibility score.
     *
     * Returns keys:
     *  - jpegScore (Double, 0.0–1.0, higher = more credible)
     *  - jpegBytesPerMegapixel (Double)
     *  - jpegIsJpeg (Boolean)
     *  - jpegFlags (String, human-readable summary)
     *  - jpegError (String, only if something went wrong)
     */
    public Map<String, Object> analyze(File file) {
        Map<String, Object> result = new HashMap<>();

        try {
            // ---- Load image to get dimensions ----
            BufferedImage img = ImageIO.read(file);
            if (img == null) {
                result.put("jpegScore", DEFAULT_CREDIBILITY_SCORE);
                result.put("jpegError", "Could not load image as BufferedImage");
                return result;
            }

            int width = img.getWidth();
            int height = img.getHeight();
            long fileSizeBytes = file.length();

            // ---- Read metadata ----
            Metadata metadata = ImageMetadataReader.readMetadata(file);
            JpegDirectory jpegDir = metadata.getFirstDirectoryOfType(JpegDirectory.class);

            boolean isJpeg = (jpegDir != null);
            result.put("jpegIsJpeg", isJpeg);

            StringBuilder flags = new StringBuilder();
            double credibilityScore = 0.0;

            if (!isJpeg) {
                // Not a JPEG or no JPEG-specific metadata
                credibilityScore += DEFAULT_CREDIBILITY_SCORE;
                flags.append("No JPEG directory found; possibly non-JPEG or stripped metadata; ");
                result.put("jpegScore", credibilityScore);
                result.put("jpegFlags", flags.toString());
                return result;
            } else {
                flags.append("JPEG directory present; ");

                // You can optionally inspect known tags here, e.g.:
                // jpegDir.getDescription(JpegDirectory.TAG_COMPRESSION_TYPE);
                // jpegDir.getDescription(JpegDirectory.TAG_DATA_PRECISION);
                // But they’re not super strong forensic signals by themselves.
            }

            // ---- File size vs resolution heuristic ----
            double megapixels = (width * height) / 1_000_000.0;
            double bytesPerMP = megapixels > 0 ? (fileSizeBytes / megapixels) : fileSizeBytes;
            result.put("jpegBytesPerMegapixel", bytesPerMP);

            // Very low bytes per megapixel often means heavy recompression / strong compression
            if (bytesPerMP < 200_000) { // < 200 KB per megapixel
                credibilityScore += 0.0;
                flags.append("Very small file size for resolution (possible heavy recompression or multiple exports); ");
            } else if (bytesPerMP < 400_000) {
                credibilityScore += 0.75;
                flags.append("Small file size for resolution (moderate compression), slightly suspicious, but most likely legitimate; ");
            } else {
                flags.append("File size reasonable for resolution; ");
                credibilityScore += 1.0;
            }

            // ---- Clamp score to [0,1] ----
            credibilityScore = Math.max(0.0, Math.min(1.0, credibilityScore));

            result.put("jpegScore", credibilityScore);
            result.put("jpegFlags", flags.toString());

        } catch (Exception e) {
            result.put("jpegScore", DEFAULT_CREDIBILITY_SCORE);
            result.put("jpegError", e.getMessage());
        }

        return result;
    }
}
