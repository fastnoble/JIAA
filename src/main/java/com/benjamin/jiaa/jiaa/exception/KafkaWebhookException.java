package com.benjamin.jiaa.jiaa.exception;

public class KafkaWebhookException extends RuntimeException {

    public KafkaWebhookException(String message) {
        super(message);
    }

    public KafkaWebhookException(String message, Throwable cause) {
        super(message, cause);
    }

}
