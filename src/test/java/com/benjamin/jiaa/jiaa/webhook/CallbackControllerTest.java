package com.benjamin.jiaa.jiaa.webhook;

import com.benjamin.jiaa.jiaa.model.AnalysisResult;
import com.benjamin.jiaa.jiaa.model.KafkaImageResult;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class CallbackControllerTest {

    @Test
    void receiveCallbackShouldAcceptPayloadAndReturnOk() {
        CallbackController controller = new CallbackController();
        KafkaImageResult result = new KafkaImageResult();
        result.setRequestId("abc123");
        result.setAnalysis(new AnalysisResult());

        ResponseEntity<String> response = controller.receiveCallback(result);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Callback received", response.getBody());
    }
}
