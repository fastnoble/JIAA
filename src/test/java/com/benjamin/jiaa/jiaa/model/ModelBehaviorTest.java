package com.benjamin.jiaa.jiaa.model;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ModelBehaviorTest {

    @Test
    void kafkaImageRequestStoresEveryField() {
        KafkaImageRequest request = new KafkaImageRequest();
        byte[] bytes = {1, 2, 3};

        request.setRequestId("request-1");
        request.setImageBytes(bytes);
        request.setFilename("image.png");
        request.setCallbackUrl("http://callback");

        assertEquals("request-1", request.getRequestId());
        assertArrayEquals(bytes, request.getImageBytes());
        assertEquals("image.png", request.getFilename());
        assertEquals("http://callback", request.getCallbackUrl());
    }

    @Test
    void analysisResultStoresAllValuesAndToString() {
        AnalysisResult result = new AnalysisResult();
        Map<String, Object> metadata = Map.of("metadataScore", 0.5);
        Map<String, Object> ela = Map.of("elaPenalty", 0.0);
        Map<String, Object> noise = Map.of("noiseScore", 0.7);
        Map<String, Object> jpeg = Map.of("jpegScore", 0.8);

        result.setAuthenticityScore(0.6);
        result.setMetadataScore(0.5);
        result.setElaPenalty(0.0);
        result.setNoiseScore(0.7);
        result.setJpegScore(0.8);
        result.setReasoning("reason");
        result.setMetadata(metadata);
        result.setEla(ela);
        result.setNoise(noise);
        result.setJpegResults(jpeg);

        assertEquals(0.6, result.getAuthenticityScore());
        assertEquals(0.5, result.getMetadataScore());
        assertEquals(0.0, result.getElaPenalty());
        assertEquals(0.7, result.getNoiseScore());
        assertEquals(0.8, result.getJpegScore());
        assertEquals("reason", result.getReasoning());
        assertSame(metadata, result.getMetadata());
        assertSame(ela, result.getEla());
        assertSame(noise, result.getNoise());
        assertSame(jpeg, result.getJpegResults());
        assertTrue(result.toString().contains("authenticityScore=0.6"));
    }
}
