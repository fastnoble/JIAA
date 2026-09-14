package com.benjamin.jiaa.jiaa.webhook;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.benjamin.jiaa.jiaa.model.KafkaImageResult;

@RestController
public class CallbackController {
    private static final Logger log = LoggerFactory.getLogger(CallbackController.class);

    @PostMapping("/api/callback")
    public ResponseEntity<String> receiveCallback(@RequestBody KafkaImageResult result) {

        log.info("Received callback for requestId: {}", result.getRequestId());
        log.info("Analysis: {}", result.getAnalysis());

        return ResponseEntity.ok("Callback received");
    }
}
