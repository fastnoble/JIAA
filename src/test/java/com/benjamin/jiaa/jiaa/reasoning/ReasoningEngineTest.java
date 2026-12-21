package com.benjamin.jiaa.jiaa.reasoning;

import com.benjamin.jiaa.jiaa.model.AnalysisResult;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class ReasoningEngineTest {

    @Test
    void canBeInstantiated() {
        assertTrue(new ReasoningEngine() instanceof ReasoningEngine);
    }

    private AnalysisResult result(double metadata, double ela, double noise, double jpeg, double auth) {
        AnalysisResult r = new AnalysisResult();
        r.setMetadataScore(metadata);
        r.setElaPenalty(ela);
        r.setNoiseScore(noise);
        r.setJpegScore(jpeg);
        r.setAuthenticityScore(auth);
        return r;
    }

    @Test
    void testLowMetadataLowElaLowNoiseLowJpegLowAuth() {
        AnalysisResult r = result(0.1, 0.3, 0.1, 0.1, 0.1);
        String reasoning = ReasoningEngine.generateReasoning(r);

        assertTrue(reasoning.contains("Metadata shows signs of editing software or modification"));
        assertTrue(reasoning.contains("Compression analysis shows unusually uniform error levels"));
        assertTrue(reasoning.contains("Noise texture is unusually smooth or uniform"));
        assertTrue(reasoning.contains("JPEG compression characteristics are highly suspicious"));
        assertTrue(reasoning.contains("strong indicators of synthetic generation"));
    }

    @Test
    void testMediumMetadataMediumElaMediumNoiseMediumJpegMediumAuth() {
        AnalysisResult r = result(0.4, 0.0, 0.5, 0.6, 0.4);
        String reasoning = ReasoningEngine.generateReasoning(r);

        assertTrue(reasoning.contains("Metadata contains nothing strongly suspicious"));
        assertTrue(reasoning.contains("Compression patterns show no strong signs of synthetic generation or manipulation"));
        assertTrue(reasoning.contains("Noise characteristics appear mostly natural"));
        assertTrue(reasoning.contains("JPEG compression shows moderate irregularities"));
        assertTrue(reasoning.contains("contains some suspicious characteristics"));
    }

    @Test
    void testHighMetadataHighElaHighNoiseHighJpegHighAuth() {
        AnalysisResult r = result(0.8, 0.0, 0.8, 0.9, 0.9);
        String reasoning = ReasoningEngine.generateReasoning(r);

        assertTrue(reasoning.contains("Metadata shows indicators of authenticity"));
        assertTrue(reasoning.contains("Compression patterns show no strong signs of synthetic generation or manipulation"));
        assertTrue(reasoning.contains("Noise texture is chaotic and natural"));
        assertTrue(reasoning.contains("JPEG compression appears normal"));
        assertTrue(reasoning.contains("appears fully authentic"));
    }

    @Test
    void testBoundaryValues() {
        AnalysisResult r = result(0.3, 0.0, 0.4, 0.5, 0.35);
        String reasoning = ReasoningEngine.generateReasoning(r);

        assertTrue(reasoning.contains("Metadata shows signs of editing software or modification"));
        assertTrue(reasoning.contains("Compression patterns show no strong signs of synthetic generation or manipulation"));
        assertTrue(reasoning.contains("Noise characteristics appear mostly natural"));
        assertTrue(reasoning.contains("JPEG compression characteristics are highly suspicious"));
        assertTrue(reasoning.contains("contains some suspicious characteristics"));
    }

    @Test
    void testMiddleAuthenticityRange() {
        AnalysisResult r = result(0.8, 0.0, 0.8, 0.9, 0.6);
        String reasoning = ReasoningEngine.generateReasoning(r);

        assertTrue(reasoning.contains("appears authentic with minor characteristics"));
    }
}


