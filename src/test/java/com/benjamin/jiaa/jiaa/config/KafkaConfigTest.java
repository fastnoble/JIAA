package com.benjamin.jiaa.jiaa.config;

import org.apache.kafka.clients.producer.ProducerConfig;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;

import com.benjamin.jiaa.jiaa.model.KafkaImageRequest;
import com.benjamin.jiaa.jiaa.model.KafkaImageResult;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class KafkaConfigTest {

    private final KafkaConfig config = new KafkaConfig();

    @Test
    void createsRequestProducerAndTemplate() {
        ProducerFactory<String, KafkaImageRequest> factory = config.requestProducerFactory();
        KafkaTemplate<String, KafkaImageRequest> template = config.requestKafkaTemplate();

        assertNotNull(factory);
        assertNotNull(template);
        assertEquals(KafkaConstants.KAFKA_BOOTSTRAP_SERVERS,
                factory.getConfigurationProperties().get(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG));
        assertNotNull(template.getProducerFactory());
    }

    @Test
    void createsResultProducerAndTemplate() {
        ProducerFactory<String, KafkaImageResult> factory = config.resultProducerFactory();
        KafkaTemplate<String, KafkaImageResult> template = config.resultKafkaTemplate();

        assertNotNull(factory);
        assertNotNull(template);
        assertEquals(KafkaConstants.ACKS_CONFIG,
                factory.getConfigurationProperties().get(ProducerConfig.ACKS_CONFIG));
        assertNotNull(template.getProducerFactory());
    }

    @Test
    void producerFactoriesUseExpectedTypes() {
        assertNotNull(config.requestProducerFactory());
        assertNotNull(config.resultProducerFactory());
        assertNotNull(config.requestProducerFactory().getConfigurationProperties());
        assertNotNull(config.resultProducerFactory().getConfigurationProperties());
    }
}
