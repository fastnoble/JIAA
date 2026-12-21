package com.benjamin.jiaa.jiaa.service;

import com.benjamin.jiaa.jiaa.exception.KafkaWebhookException;
import com.benjamin.jiaa.jiaa.model.AnalysisResult;
import com.benjamin.jiaa.jiaa.model.KafkaImageRequest;
import com.benjamin.jiaa.jiaa.webhook.CallbackDispatcher;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

class KafkaImageConsumerTest {

    private ImageAnalysisService imageAnalysisService;
    private CallbackDispatcher callbackDispatcher;
    private KafkaImageConsumer consumer;

    @BeforeEach
    void setup() {
        imageAnalysisService = mock(ImageAnalysisService.class);
        callbackDispatcher = mock(CallbackDispatcher.class);
        consumer = new KafkaImageConsumer(imageAnalysisService, callbackDispatcher);
    }

    private KafkaImageRequest buildRequest() {
        KafkaImageRequest req = new KafkaImageRequest();
        req.setRequestId("abc123");
        req.setCallbackUrl("https://example.com/callback");
        req.setImageBytes(new byte[]{1, 2, 3});
        return req;
    }

    private AnalysisResult buildAnalysis() {
        AnalysisResult ar = new AnalysisResult();
        ar.setAuthenticityScore(0.85);
        ar.setMetadataScore(0.90);
        ar.setNoiseScore(0.70);
        return ar;
    }

    // ------------------------------------------------------------
    // 1. SUCCESS ON FIRST ATTEMPT
    // ------------------------------------------------------------
    @Test
    void testConsumeSuccessOnFirstAttempt() {
        KafkaImageRequest req = buildRequest();
        AnalysisResult analysis = buildAnalysis();

        when(imageAnalysisService.analyzeBytes(req.getImageBytes()))
                .thenReturn(analysis);

        // No exception thrown by callbackDispatcher
        doNothing().when(callbackDispatcher)
                .sendCallback(eq(req.getCallbackUrl()), any());

        consumer.consume(req);

        // Verify callback was called exactly once
        verify(callbackDispatcher, times(1))
                .sendCallback(eq(req.getCallbackUrl()), any());
    }

    // ------------------------------------------------------------
    // 2. SUCCESS AFTER RETRIES
    // ------------------------------------------------------------
    @Test
    void testConsumeSuccessAfterRetries() throws Exception {
        KafkaImageRequest req = buildRequest();
        AnalysisResult analysis = buildAnalysis();

        when(imageAnalysisService.analyzeBytes(req.getImageBytes()))
                .thenReturn(analysis);

        // Fail first 2 attempts, succeed on 3rd
        doThrow(new RuntimeException("fail 1"))
                .doThrow(new RuntimeException("fail 2"))
                .doNothing()
                .when(callbackDispatcher)
                .sendCallback(eq(req.getCallbackUrl()), any());

        consumer.consume(req);

        // Should be called 3 times
        verify(callbackDispatcher, times(3))
                .sendCallback(eq(req.getCallbackUrl()), any());
    }

    // ------------------------------------------------------------
    // 3. FAILURE AFTER MAX RETRIES
    // ------------------------------------------------------------
    @Test
    void testConsumeFailsAfterMaxRetries() {
        KafkaImageRequest req = buildRequest();
        AnalysisResult analysis = buildAnalysis();

        when(imageAnalysisService.analyzeBytes(req.getImageBytes()))
                .thenReturn(analysis);

        // Always fail
        doThrow(new RuntimeException("always failing"))
                .when(callbackDispatcher)
                .sendCallback(eq(req.getCallbackUrl()), any());

        KafkaWebhookException ex = assertThrows(
                KafkaWebhookException.class,
                () -> consumer.consume(req)
        );

        assertTrue(ex.getMessage().contains("Failed to send callback after 3 attempts"));

        // Verify 3 attempts
        verify(callbackDispatcher, times(3))
                .sendCallback(eq(req.getCallbackUrl()), any());
    }

    @Test
    void testListenDelegatesToConsume() {
        KafkaImageRequest req = buildRequest();
        AnalysisResult analysis = buildAnalysis();
        when(imageAnalysisService.analyzeBytes(req.getImageBytes())).thenReturn(analysis);

        consumer.listen(req);

        verify(callbackDispatcher).sendCallback(eq(req.getCallbackUrl()), any());
    }

    @Test
    void testConsumePropagatesAnalysisFailure() {
        KafkaImageRequest req = buildRequest();
        when(imageAnalysisService.analyzeBytes(req.getImageBytes()))
                .thenThrow(new IllegalStateException("analysis failed"));

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> consumer.consume(req)
        );

        assertEquals("analysis failed", exception.getMessage());
        verifyNoInteractions(callbackDispatcher);
    }
}
