package com.benjamin.jiaa.jiaa.service;

import com.benjamin.jiaa.jiaa.model.KafkaImageRequest;
import com.benjamin.jiaa.jiaa.model.KafkaImageResult;
import com.benjamin.jiaa.jiaa.webhook.CallbackDispatcher;
import com.benjamin.jiaa.jiaa.config.KafkaConstants;
import com.benjamin.jiaa.jiaa.exception.KafkaWebhookException;
import com.benjamin.jiaa.jiaa.model.AnalysisResult;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class KafkaImageConsumer {

    private static final Logger log = LoggerFactory.getLogger(KafkaImageConsumer.class);

    private static final int MAX_RETRIES = 3;
    private static final long INITIAL_BACKOFF_MILLIS = 2000; // 2 seconds

    private final ImageAnalysisService imageAnalysisService;
    private final CallbackDispatcher callbackDispatcher;

    public KafkaImageConsumer(ImageAnalysisService imageAnalysisService,
                              CallbackDispatcher callbackDispatcher) {
        this.imageAnalysisService = imageAnalysisService;
        this.callbackDispatcher = callbackDispatcher;
    }

    @KafkaListener(topics = KafkaConstants.KAFKA_REQUEST_TOPIC, groupId = KafkaConstants.KAFKA_GROUP_ID)
    public void listen(KafkaImageRequest request) {
        log.info("Received Kafka image request. requestId={} callbackUrl={}",
                request.getRequestId(), request.getCallbackUrl());
        consume(request);
    }

    public void consume(KafkaImageRequest request) {

        log.info("Starting analysis for requestId={}", request.getRequestId());

        // ---- Run analysis ----
        AnalysisResult analysis;
        try {
            log.debug("Invoking ImageAnalysisService for requestId={}", request.getRequestId());
            analysis = imageAnalysisService.analyzeBytes(request.getImageBytes());
        } catch (Exception e) {
            log.error("Image analysis failed for requestId={}: {}", request.getRequestId(), e.getMessage(), e);
            throw e;
        }

        KafkaImageResult result = new KafkaImageResult();
        result.setRequestId(request.getRequestId());
        result.setAnalysis(analysis);

        long backoffMillis = INITIAL_BACKOFF_MILLIS;

        // ---- Webhook callback with retry ----
        for (int attempt = 1; attempt <= MAX_RETRIES; attempt++) {
            try {
                log.info("Sending webhook callback (attempt {} of {}) for requestId={} to {}",
                        attempt, MAX_RETRIES, request.getRequestId(), request.getCallbackUrl());

                callbackDispatcher.sendCallback(request.getCallbackUrl(), result);

                log.info("Webhook callback succeeded for requestId={}", request.getRequestId());
                return;

            } catch (Exception e) {

                log.error("Webhook attempt {} failed for requestId={}: {}",
                        attempt, request.getRequestId(), e.getMessage(), e);

                if (attempt == MAX_RETRIES) {
                    log.error("Max retries reached for requestId={}. Throwing KafkaWebhookException.",
                            request.getRequestId());

                    throw new KafkaWebhookException(
                            "Failed to send callback after " + MAX_RETRIES +
                                    " attempts for requestId: " + request.getRequestId(),
                            e
                    );
                }

                // ---- Exponential backoff ----
                log.warn("Retrying webhook for requestId={} after {} ms (attempt {} of {})",
                        request.getRequestId(), backoffMillis, attempt, MAX_RETRIES);

                try {
                    Thread.sleep(backoffMillis);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    log.error("Retry interrupted for requestId={}", request.getRequestId());
                    throw new KafkaWebhookException(
                            "Retry interrupted for requestId: " + request.getRequestId(), ie);
                }

                backoffMillis *= 2; // exponential backoff
            }
        }
    }
}



