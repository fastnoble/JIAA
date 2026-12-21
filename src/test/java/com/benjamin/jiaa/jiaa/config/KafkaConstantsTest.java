package com.benjamin.jiaa.jiaa.config;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class KafkaConstantsTest {

    @Test
    void canBeInstantiatedAndExposesProjectSettings() {
        assertEquals("localhost:9092", new KafkaConstants().KAFKA_BOOTSTRAP_SERVERS);
        assertEquals("jiaa", KafkaConstants.KAFKA_GROUP_ID);
        assertEquals(3, KafkaConstants.REQUEST_TOPIC_PARTITIONS);
    }
}
