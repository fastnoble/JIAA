package com.benjamin.jiaa.jiaa.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class KafkaTopicConfig {

    @Bean
    public NewTopic jiaaRequestsTopic() {
        return new NewTopic("jiaa.requests", KafkaConstants.REQUEST_TOPIC_PARTITIONS, (short) 1);
    }

    @Bean
    public NewTopic jiaaResultsTopic() {
        return new NewTopic("jiaa.results", KafkaConstants.RESULT_TOPIC_PARTITIONS, (short) 1);
    }

    @Bean
    public NewTopic jiaaRequestsDlqTopic() {
        return new NewTopic("jiaa.requests.dlq", KafkaConstants.DLQ_TOPIC_PARTITIONS, (short) 1);
    }
}
