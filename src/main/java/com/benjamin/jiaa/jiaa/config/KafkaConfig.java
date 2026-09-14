package com.benjamin.jiaa.jiaa.config;

import java.util.HashMap;
import java.util.Map;

import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.support.serializer.JsonSerializer;

import com.benjamin.jiaa.jiaa.model.KafkaImageRequest;
import com.benjamin.jiaa.jiaa.model.KafkaImageResult;

@Configuration
public class KafkaConfig {

    private Map<String, Object> baseProducerConfig() {
        Map<String, Object> config = new HashMap<>();

        config.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, KafkaConstants.KAFKA_BOOTSTRAP_SERVERS);
        config.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        config.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);

        // Recommended Spring Kafka JSON settings
        config.put("spring.json.add.type.headers", false);
        config.put("spring.json.trusted.packages", KafkaConstants.MODEL_PATH);
        config.put("spring.json.use.type.mapper.for.key", false);

        // Reliability
        config.put(ProducerConfig.ACKS_CONFIG, KafkaConstants.ACKS_CONFIG);

        // Optional performance tuning
        config.put(ProducerConfig.LINGER_MS_CONFIG, KafkaConstants.LINGER_MS_CONFIG);
        config.put(ProducerConfig.BATCH_SIZE_CONFIG, KafkaConstants.BATCH_SIZE_CONFIG);

        return config;
    }

    @Bean
    public ProducerFactory<String, KafkaImageRequest> requestProducerFactory() {
        return new DefaultKafkaProducerFactory<>(baseProducerConfig());
    }

    @Bean
    public KafkaTemplate<String, KafkaImageRequest> requestKafkaTemplate() {
        return new KafkaTemplate<>(requestProducerFactory());
    }

    @Bean
    public ProducerFactory<String, KafkaImageResult> resultProducerFactory() {
        return new DefaultKafkaProducerFactory<>(baseProducerConfig());
    }

    @Bean
    public KafkaTemplate<String, KafkaImageResult> resultKafkaTemplate() {
        return new KafkaTemplate<>(resultProducerFactory());
    }
}