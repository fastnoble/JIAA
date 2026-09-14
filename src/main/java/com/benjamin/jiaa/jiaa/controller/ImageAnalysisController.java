package com.benjamin.jiaa.jiaa.controller;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.benjamin.jiaa.jiaa.model.AnalysisResult;
import com.benjamin.jiaa.jiaa.model.KafkaImageRequest;
import com.benjamin.jiaa.jiaa.service.ImageAnalysisService;
import com.benjamin.jiaa.jiaa.service.KafkaImageProducer;

@RestController
@RequestMapping("/api")
public class ImageAnalysisController {

    private final ImageAnalysisService analysisService;

    private final KafkaImageProducer kafkaImageProducer;

    public ImageAnalysisController(ImageAnalysisService analysisService, KafkaImageProducer kafkaImageProducer) {
        this.analysisService = analysisService;
        this.kafkaImageProducer = kafkaImageProducer;
    }

    @PostMapping("/analyze")
    public AnalysisResult analyze(@RequestParam("file") MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Uploaded file is empty or missing");
        }

        return analysisService.analyzeImage(file);
    }

    @PostMapping("/analyze/async")
    public ResponseEntity<String> analyzeAsync(@RequestParam("file") MultipartFile file) throws Exception {

        KafkaImageRequest req = new KafkaImageRequest();
        req.setRequestId(UUID.randomUUID().toString());
        req.setImageBytes(file.getBytes());
        req.setCallbackUrl("http://localhost:8080/api/callback");

        kafkaImageProducer.send(req);

        return ResponseEntity.accepted().body("Image queued for async analysis");
    }

}


