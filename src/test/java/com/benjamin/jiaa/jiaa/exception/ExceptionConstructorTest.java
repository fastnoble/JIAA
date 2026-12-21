package com.benjamin.jiaa.jiaa.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class ExceptionConstructorTest {

    @Test
    void exceptionCauseConstructorsStoreMessageAndCause() {
        RuntimeException cause = new RuntimeException("cause");

        KafkaWebhookException webhook = new KafkaWebhookException("webhook", cause);
        FileConversionException conversion = new FileConversionException("conversion", cause);
        ImageReadException read = new ImageReadException("read", cause);

        assertEquals("webhook", webhook.getMessage());
        assertSame(cause, webhook.getCause());
        assertEquals("conversion", conversion.getMessage());
        assertSame(cause, conversion.getCause());
        assertEquals("read", read.getMessage());
        assertSame(cause, read.getCause());
    }

    @Test
    void exceptionMessageConstructorsStoreMessage() {
        assertEquals("webhook", new KafkaWebhookException("webhook").getMessage());
        assertEquals("conversion", new FileConversionException("conversion").getMessage());
        assertEquals("read", new ImageReadException("read").getMessage());
    }
}
