package com.benjamin.jiaa.jiaa.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class KafkaTopicConfigTest {

    private final KafkaTopicConfig config = new KafkaTopicConfig();

    @Test
    void createsAllProjectTopics() {
        assertTopic(config.jiaaRequestsTopic(), KafkaConstants.KAFKA_REQUEST_TOPIC,
                KafkaConstants.REQUEST_TOPIC_PARTITIONS);
        assertTopic(config.jiaaResultsTopic(), "jiaa.results",
                KafkaConstants.RESULT_TOPIC_PARTITIONS);
        assertTopic(config.jiaaRequestsDlqTopic(), "jiaa.requests.dlq",
                KafkaConstants.DLQ_TOPIC_PARTITIONS);
    }

    private void assertTopic(NewTopic topic, String name, int partitions) {
        assertEquals(name, topic.name());
        assertEquals(partitions, topic.numPartitions());
        assertEquals(1, topic.replicationFactor());
    }
}
