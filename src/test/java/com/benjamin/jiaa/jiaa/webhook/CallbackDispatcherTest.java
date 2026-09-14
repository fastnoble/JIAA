package com.benjamin.jiaa.jiaa.webhook;

import com.benjamin.jiaa.jiaa.model.KafkaImageResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class CallbackDispatcherTest {

    private CallbackDispatcher dispatcher;
    private RestTemplate restTemplate;

    @BeforeEach
    void setup() throws Exception {
        dispatcher = new CallbackDispatcher();
        restTemplate = mock(RestTemplate.class);

        Field restTemplateField = CallbackDispatcher.class.getDeclaredField("restTemplate");
        restTemplateField.setAccessible(true);
        restTemplateField.set(dispatcher, restTemplate);
    }

    @Test
    void sendCallbackShouldPostToConfiguredUrl() {
        String callbackUrl = "https://example.com/callback";
        KafkaImageResult result = new KafkaImageResult();
        result.setRequestId("abc123");

        when(restTemplate.postForEntity(callbackUrl, result, Void.class))
                .thenReturn(ResponseEntity.ok().build());

        dispatcher.sendCallback(callbackUrl, result);

        verify(restTemplate, times(1))
                .postForEntity(callbackUrl, result, Void.class);
    }

    @Test
    void sendCallbackShouldPropagateRemoteFailure() {
        String callbackUrl = "https://example.com/callback";
        KafkaImageResult result = new KafkaImageResult();
        result.setRequestId("abc123");

        when(restTemplate.postForEntity(callbackUrl, result, Void.class))
                .thenThrow(new RuntimeException("callback failed"));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> dispatcher.sendCallback(callbackUrl, result));

        assert ex.getMessage().contains("callback failed");
        verify(restTemplate, times(1))
                .postForEntity(callbackUrl, result, Void.class);
    }
}
