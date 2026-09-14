package com.benjamin.jiaa.jiaa.webhook;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import com.benjamin.jiaa.jiaa.model.KafkaImageResult;

@Component
public class CallbackDispatcher {

    private static final Logger log = LoggerFactory.getLogger(CallbackDispatcher.class);

    private final RestTemplate restTemplate = new RestTemplate();

    public void sendCallback(String callbackUrl, KafkaImageResult result) {
        log.info("Dispatching webhook callback to {}", callbackUrl);
        log.debug("Callback payload for requestId={}: {}", 
                  result.getRequestId(), result);

        try {
            restTemplate.postForEntity(callbackUrl, result, Void.class);
            log.info("Webhook callback succeeded for requestId={}", result.getRequestId());
        } catch (Exception e) {
            log.error("Webhook callback FAILED for requestId={} to {}: {}", 
                      result.getRequestId(), callbackUrl, e.getMessage(), e);
            throw e;
        }
    }
}