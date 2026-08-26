package com.benjamin.jiaa.jiaa.reasoning;

import com.benjamin.jiaa.jiaa.model.AnalysisResult;

public class ReasoningEngine {

    public static String generateReasoning(AnalysisResult result) {
        StringBuilder sb = new StringBuilder();

        double metadata = result.getMetadataScore();
        double ela = result.getElaScore();
        double noise = result.getNoiseScore();
        double auth = result.getAuthenticityScore();

        // -----------------------------
        // Metadata Reasoning (updated)
        // -----------------------------
        if (metadata <= 0.2) {
            sb.append("Metadata is minimal or missing, which is common for real photos that have been compressed, uploaded, or edited by apps. ");
        } else if (metadata <= 0.5) {
            sb.append("Metadata contains some indicators of editing or export, but nothing strongly suspicious. ");
        } else {
            sb.append("Metadata shows signs of editing software or modification, which may indicate manipulation. ");
        }

        // -----------------------------
        // ELA Reasoning (updated)
        // -----------------------------
        if (ela < 0.2) {
            sb.append("Compression analysis shows unusually uniform error levels, which can indicate synthetic generation or heavy editing. ");
        } else if (ela < 0.5) {
            sb.append("Compression patterns appear normal for typical camera or phone images. ");
        } else {
            sb.append("Compression patterns appear highly natural and consistent with authentic photographs. ");
        }

        // -----------------------------
        // Noise Reasoning (updated)
        // -----------------------------
        // IMPORTANT: High noise = authentic, low noise = suspicious
        if (noise < 0.3) {
            sb.append("Noise texture is unusually smooth or uniform, which is common in AI-generated images. ");
        } else if (noise < 0.6) {
            sb.append("Noise characteristics appear mostly natural with minor irregularities. ");
        } else {
            sb.append("Noise texture is chaotic and natural, strongly consistent with real photographic images. ");
        }

        // -----------------------------
        // Final Authenticity Reasoning
        // -----------------------------
        if (auth < 0.25) {
            sb.append("Overall, the image shows strong indicators of synthetic generation or heavy manipulation.");
        } else if (auth < 0.45) {
            sb.append("Overall, the image contains some suspicious characteristics but still leans toward being authentic.");
        } else if (auth < 0.75) {
            sb.append("Overall, the image appears authentic with minor characteristics worth reviewing.");
        } else {
            sb.append("Overall, the image appears fully authentic and consistent with real photographic content.");
        }

        return sb.toString().trim();
    }
}


