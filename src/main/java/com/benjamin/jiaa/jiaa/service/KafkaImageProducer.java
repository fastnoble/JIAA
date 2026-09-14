package com.benjamin.jiaa.jiaa.service;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.benjamin.jiaa.jiaa.config.KafkaConstants;
import com.benjamin.jiaa.jiaa.model.KafkaImageRequest;

@Service
public class KafkaImageProducer {
    private final KafkaTemplate<String, KafkaImageRequest> kafkaTemplate;

    public KafkaImageProducer(KafkaTemplate<String, KafkaImageRequest> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void send(KafkaImageRequest request) {
        kafkaTemplate.send(KafkaConstants.KAFKA_REQUEST_TOPIC, request.getRequestId(), request);
    }
    
}
