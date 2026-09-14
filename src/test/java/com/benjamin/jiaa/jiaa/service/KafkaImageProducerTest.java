package com.benjamin.jiaa.jiaa.service;

import com.benjamin.jiaa.jiaa.model.KafkaImageRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.kafka.core.KafkaTemplate;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

class KafkaImageProducerTest {

    private KafkaTemplate<String, KafkaImageRequest> kafkaTemplate;
    private KafkaImageProducer producer;

    @SuppressWarnings("unchecked")
    @BeforeEach
    void setup() {
        kafkaTemplate = mock(KafkaTemplate.class);
        producer = new KafkaImageProducer(kafkaTemplate);
    }

    private KafkaImageRequest buildRequest() {
        KafkaImageRequest req = new KafkaImageRequest();
        req.setRequestId("req-123");
        req.setFilename("test.jpg");
        req.setCallbackUrl("https://example.com/callback");
        req.setImageBytes(new byte[]{1, 2, 3});
        return req;
    }

    @Test
    void testSendPublishesToCorrectTopicWithCorrectKeyAndPayload() {
        KafkaImageRequest request = buildRequest();

        producer.send(request);

        ArgumentCaptor<String> topicCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> keyCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<KafkaImageRequest> valueCaptor = ArgumentCaptor.forClass(KafkaImageRequest.class);

        verify(kafkaTemplate, times(1))
                .send(topicCaptor.capture(), keyCaptor.capture(), valueCaptor.capture());

        assertEquals("jiaa.requests", topicCaptor.getValue());
        assertEquals("req-123", keyCaptor.getValue());
        assertEquals(request, valueCaptor.getValue());
    }
}

