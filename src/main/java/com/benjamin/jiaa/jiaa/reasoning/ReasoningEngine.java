package com.benjamin.jiaa.jiaa.reasoning;

import com.benjamin.jiaa.jiaa.model.AnalysisResult;

public class ReasoningEngine {

    public static String generateReasoning(AnalysisResult result) {
        StringBuilder sb = new StringBuilder();

        double metadata = result.getMetadataScore();
        double ela = result.getElaScore();
        double noise = result.getNoiseScore();
        double jpeg = result.getJpegScore();
        double auth = result.getAuthenticityScore();

        // -----------------------------
        // Metadata Reasoning
        // -----------------------------
        if (metadata <= 0.3) {
            sb.append("Metadata shows signs of editing software or modification, which may indicate manipulation.");
        } else if (metadata <= 0.5) {
            sb.append("Metadata contains nothing strongly suspicious, however no definitive indicators of authenticity are present. ");
        } else {
            sb.append("Metadata shows indicators of authenticity, such as camera make/model and EXIF data. ");
        }

        // -----------------------------
        // ELA Reasoning
        // -----------------------------
        if (ela < 0.2) {
            sb.append("Compression analysis shows unusually uniform error levels, which can indicate synthetic generation or heavy editing. ");
        } else if (ela < 0.5) {
            sb.append("Compression patterns appear normal for typical camera or phone images. ");
        } else {
            sb.append("Compression patterns appear highly natural and consistent with authentic photographs. ");
        }

        // -----------------------------
        // Noise Reasoning
        // -----------------------------
        if (noise < 0.4) {
            sb.append("Noise texture is unusually smooth or uniform, which is common in AI-generated images. ");
        } else if (noise < 0.6) {
            sb.append("Noise characteristics appear mostly natural with minor irregularities. ");
        } else {
            sb.append("Noise texture is chaotic and natural, strongly consistent with real photographic images. ");
        }

        
        // -----------------------------
        // JPEG Compression Reasoning (NEW)
        // -----------------------------
        if (jpeg > 0.8) {
            sb.append("JPEG compression appears normal and consistent with typical camera-generated JPEG images. ");
        } else if (jpeg > 0.5) {
            sb.append("JPEG compression shows moderate irregularities that may indicate editing, recompression, or export through social media platforms. ");
        } else {
            sb.append("JPEG compression characteristics are highly suspicious, suggesting heavy recompression, multiple exports, or non-standard encoding. ");
        }

        // -----------------------------
        // Final Authenticity Reasoning
        // -----------------------------
        if (auth < 0.35) {
            sb.append("Overall, the image shows strong indicators of synthetic generation or heavy manipulation.");
        } else if (auth < 0.5) {
            sb.append("Overall, the image contains some suspicious characteristics but still leans toward being authentic.");
        } else if (auth < 0.75) {
            sb.append("Overall, the image appears authentic with minor characteristics worth reviewing.");
        } else {
            sb.append("Overall, the image appears fully authentic and consistent with real photographic content.");
        }

        return sb.toString().trim();
    }
}


