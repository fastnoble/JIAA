package com.benjamin.jiaa.jiaa.config;

import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;

import com.benjamin.jiaa.jiaa.model.KafkaImageRequest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class KafkaConsumerConfigTest {

    private final KafkaConsumerConfig config = new KafkaConsumerConfig();

    @Test
    void createsConsumerFactoryWithKafkaSettings() {
        ConsumerFactory<String, KafkaImageRequest> factory = config.consumerFactory();

        assertNotNull(factory);
        assertEquals(KafkaConstants.KAFKA_BOOTSTRAP_SERVERS,
                factory.getConfigurationProperties().get(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG));
        assertEquals(KafkaConstants.KAFKA_GROUP_ID,
                factory.getConfigurationProperties().get(ConsumerConfig.GROUP_ID_CONFIG));
    }

    @Test
    void createsListenerContainerFactory() {
        ConcurrentKafkaListenerContainerFactory<String, KafkaImageRequest> factory =
                config.kafkaListenerContainerFactory();

        assertNotNull(factory);
        assertNotNull(factory.getConsumerFactory());
    }
}
