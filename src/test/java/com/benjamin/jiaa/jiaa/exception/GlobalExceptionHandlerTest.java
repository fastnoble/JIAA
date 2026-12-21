package com.benjamin.jiaa.jiaa.exception;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class GlobalExceptionHandlerTest {

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new DummyController())
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @RestController
    static class DummyController {

        @GetMapping("/illegal-arg")
        public void illegalArg() {
            throw new IllegalArgumentException("Bad input");
        }

        @GetMapping("/file-conversion")
        public void fileConversion() {
            throw new FileConversionException("Conversion failed");
        }

        @GetMapping("/image-read")
        public void imageRead() {
            throw new ImageReadException("Image unreadable");
        }

        @GetMapping("/general")
        public void general() {
            throw new RuntimeException("Unexpected");
        }

        @GetMapping("/webhook")
        public void webhook() {
            throw new KafkaWebhookException("Callback unavailable");
        }
    }

    @Test
    void testIllegalArgument() throws Exception {
        mockMvc.perform(get("/illegal-arg"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Bad input"));
    }

    @Test
    void testFileConversion() throws Exception {
        mockMvc.perform(get("/file-conversion"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().string("File conversion failed: Conversion failed"));
    }

    @Test
    void testImageRead() throws Exception {
        mockMvc.perform(get("/image-read"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Unable to read image: Image unreadable"));
    }

    @Test
    void testGeneralException() throws Exception {
        mockMvc.perform(get("/general"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().string("Error analyzing image: Unexpected"));
    }

    @Test
    void testKafkaWebhookException() throws Exception {
        mockMvc.perform(get("/webhook"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().string("Webhook callback failed: Callback unavailable"));
    }
}
