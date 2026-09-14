package com.benjamin.jiaa.jiaa.config;

public class KafkaConstants {
    public static final String KAFKA_BOOTSTRAP_SERVERS = "localhost:9092";
    public static final String KAFKA_GROUP_ID = "jiaa";
    public static final String KAFKA_REQUEST_TOPIC = "jiaa.requests";
    public static final String KAFKA_VALUE_DEFAULT_TYPE = "com.benjamin.jiaa.jiaa.model.KafkaImageRequest";
    public static final String MODEL_PATH = "com.benjamin.jiaa.jiaa.model";
    public static final String ACKS_CONFIG = "all";
    public static final int LINGER_MS_CONFIG = 5;
    public static final int BATCH_SIZE_CONFIG = 32_768;
    public static final int REQUEST_TOPIC_PARTITIONS = 3;
    public static final int RESULT_TOPIC_PARTITIONS = 3;
    public static final int DLQ_TOPIC_PARTITIONS = 3;
}
