package com.benjamin.jiaa.jiaa.controller;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;

import com.benjamin.jiaa.jiaa.model.AnalysisResult;
import com.benjamin.jiaa.jiaa.model.KafkaImageRequest;
import com.benjamin.jiaa.jiaa.service.ImageAnalysisService;
import com.benjamin.jiaa.jiaa.service.KafkaImageProducer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ImageAnalysisControllerTest {

    private final ImageAnalysisService analysisService = mock(ImageAnalysisService.class);
    private final KafkaImageProducer producer = mock(KafkaImageProducer.class);
    private final ImageAnalysisController controller =
            new ImageAnalysisController(analysisService, producer);

    @Test
    void analyzesUploadedFile() {
        MockMultipartFile file = new MockMultipartFile("file", "image.png",
                "image/png", new byte[]{1, 2, 3});
        AnalysisResult expected = new AnalysisResult();
        when(analysisService.analyzeImage(file)).thenReturn(expected);

        assertEquals(expected, controller.analyze(file));
    }

    @Test
    void rejectsMissingOrEmptyFiles() {
        assertThrows(IllegalArgumentException.class, () -> controller.analyze(null));

        MockMultipartFile empty = new MockMultipartFile("file", new byte[0]);
        assertThrows(IllegalArgumentException.class, () -> controller.analyze(empty));
    }

    @Test
    void queuesAsyncAnalysis() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "image.png",
                "image/png", new byte[]{1, 2, 3});

        ResponseEntity<String> response = controller.analyzeAsync(file);

        assertEquals(HttpStatus.ACCEPTED, response.getStatusCode());
        assertEquals("Image queued for async analysis", response.getBody());

        ArgumentCaptor<KafkaImageRequest> captor = ArgumentCaptor.forClass(KafkaImageRequest.class);
        verify(producer).send(captor.capture());
        KafkaImageRequest request = captor.getValue();
        assertNotNull(request.getRequestId());
        assertEquals("http://localhost:8080/api/callback", request.getCallbackUrl());
        assertEquals(3, request.getImageBytes().length);
    }
}
