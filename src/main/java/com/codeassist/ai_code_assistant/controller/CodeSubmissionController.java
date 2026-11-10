package com.codeassist.ai_code_assistant.controller;

import com.codeassist.ai_code_assistant.dto.CodeSubmissionRequest;
import com.codeassist.ai_code_assistant.dto.CodeSubmissionResponse;
import com.codeassist.ai_code_assistant.dto.CodeSubmissionSummary;
import com.codeassist.ai_code_assistant.service.CodeSubmissionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.DeleteMapping;

import java.util.List;

@RestController
@RequestMapping("/api/submissions")
public class CodeSubmissionController {

    private final CodeSubmissionService submissionService;

    public CodeSubmissionController(CodeSubmissionService submissionService) {
        this.submissionService = submissionService;
    }

    @PostMapping
    public ResponseEntity<CodeSubmissionResponse> createSubmission(
            @Valid @RequestBody CodeSubmissionRequest request) {
        CodeSubmissionResponse response = submissionService.createSubmission(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<CodeSubmissionSummary>> getAllSubmissions(
            @RequestParam(required = false) String language) {
        return ResponseEntity.ok(submissionService.getAllSubmissions(language));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CodeSubmissionResponse> getSubmissionById(@PathVariable Long id) {
        return ResponseEntity.ok(submissionService.getSubmissionById(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSubmission(@PathVariable Long id) {
        submissionService.deleteSubmission(id);
        return ResponseEntity.noContent().build();
    }
}