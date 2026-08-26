package com.benjamin.jiaa.jiaa.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.benjamin.jiaa.jiaa.model.AnalysisResult;
import com.benjamin.jiaa.jiaa.service.ImageAnalysisService;

@RestController
@RequestMapping("/api")
public class ImageAnalysisController {

    private final ImageAnalysisService analysisService;

    public ImageAnalysisController(ImageAnalysisService analysisService) {
        this.analysisService = analysisService;
    }

    @PostMapping("/analyze")
    public AnalysisResult analyze(@RequestParam("file") MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Uploaded file is empty or missing");
        }

        return analysisService.analyzeImage(file);
    }

}


