package com.benjamin.jiaa.jiaa.reasoning;

import com.benjamin.jiaa.jiaa.model.AnalysisResult;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class ReasoningEngineTest {

    private AnalysisResult result(double metadata, double ela, double noise, double auth) {
        AnalysisResult r = new AnalysisResult();
        r.setMetadataScore(metadata);
        r.setElaScore(ela);
        r.setNoiseScore(noise);
        r.setAuthenticityScore(auth);
        return r;
    }

    @Test
    void testLowMetadataLowElaLowNoiseLowAuth() {
        AnalysisResult r = result(0.1, 0.1, 0.1, 0.1);
        String reasoning = ReasoningEngine.generateReasoning(r);

        assertTrue(reasoning.contains("Metadata is minimal or missing"));
        assertTrue(reasoning.contains("Compression analysis shows unusually uniform error levels"));
        assertTrue(reasoning.contains("Noise texture is unusually smooth or uniform"));
        assertTrue(reasoning.contains("strong indicators of synthetic generation"));
    }

    @Test
    void testMediumMetadataMediumElaMediumNoiseMediumAuth() {
        AnalysisResult r = result(0.3, 0.3, 0.4, 0.4);
        String reasoning = ReasoningEngine.generateReasoning(r);

        assertTrue(reasoning.contains("Metadata contains some indicators of editing or export"));
        assertTrue(reasoning.contains("Compression patterns appear normal"));
        assertTrue(reasoning.contains("Noise characteristics appear mostly natural"));
        assertTrue(reasoning.contains("contains some suspicious characteristics"));
    }

    @Test
    void testHighMetadataHighElaHighNoiseHighAuth() {
        AnalysisResult r = result(0.8, 0.8, 0.8, 0.9);
        String reasoning = ReasoningEngine.generateReasoning(r);

        assertTrue(reasoning.contains("Metadata shows signs of editing software or modification"));
        assertTrue(reasoning.contains("Compression patterns appear highly natural"));
        assertTrue(reasoning.contains("Noise texture is chaotic and natural"));
        assertTrue(reasoning.contains("appears fully authentic"));
    }

    @Test
    void testBoundaryValues() {
        AnalysisResult r = result(0.2, 0.2, 0.3, 0.25);
        String reasoning = ReasoningEngine.generateReasoning(r);
        assertTrue(reasoning.contains("Metadata is minimal or missing"));
        assertTrue(reasoning.contains("Compression patterns appear normal"));
        assertTrue(reasoning.contains("Noise characteristics appear mostly natural"));
        assertTrue(reasoning.contains("contains some suspicious characteristics"));
    }
    
}

