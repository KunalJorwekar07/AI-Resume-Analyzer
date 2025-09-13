package com.resumeanalyser.Api.controller;

import com.resumeanalyser.Api.model.ResumeModel;
import com.resumeanalyser.Api.service.ResumeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;

@RestController
@RequestMapping("/api/resume") // Changed base path for clarity
public class ResumeController {

    // 1. Inject the ResumeService
    private final ResumeService resumeService;

    public ResumeController(ResumeService resumeService) {
        this.resumeService = resumeService;
    }

    // 2. Call the service to perform the real analysis
    @PostMapping("/analyze")
    public ResponseEntity<?> analyzeResume(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body("Please upload a file.");
        }
        try {
            ResumeModel analysisResult = resumeService.analyze(file);
            return ResponseEntity.ok(analysisResult);
        } catch (IOException e) {
            return ResponseEntity.status(500).body("Error analyzing resume: " + e.getMessage());
        }
    }
}