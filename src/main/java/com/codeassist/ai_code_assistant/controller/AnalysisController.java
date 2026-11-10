package com.codeassist.ai_code_assistant.controller;

import com.codeassist.ai_code_assistant.dto.AnalysisResultResponse;
import com.codeassist.ai_code_assistant.service.AnalysisService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/submissions")
public class AnalysisController {

    private final AnalysisService analysisService;

    public AnalysisController(AnalysisService analysisService) {
        this.analysisService = analysisService;
    }

    @PostMapping("/{id}/analyze")
    public ResponseEntity<AnalysisResultResponse> analyze(@PathVariable Long id) {
        AnalysisResultResponse response = analysisService.analyzeAndSave(id);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    @PostMapping("/{id}/debug")
    public ResponseEntity<AnalysisResultResponse> debug(@PathVariable Long id) {
        AnalysisResultResponse response = analysisService.debugAndSave(id);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    @PostMapping("/{id}/optimize")
    public ResponseEntity<AnalysisResultResponse> optimize(@PathVariable Long id) {
        AnalysisResultResponse response = analysisService.optimizeAndSave(id);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}