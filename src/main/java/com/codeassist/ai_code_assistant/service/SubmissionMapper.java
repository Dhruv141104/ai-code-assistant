package com.codeassist.ai_code_assistant.service;

import com.codeassist.ai_code_assistant.dto.AnalysisResultResponse;
import com.codeassist.ai_code_assistant.dto.CodeSubmissionRequest;
import com.codeassist.ai_code_assistant.dto.CodeSubmissionResponse;
import com.codeassist.ai_code_assistant.entity.AnalysisResult;
import com.codeassist.ai_code_assistant.entity.CodeSubmission;
import com.codeassist.ai_code_assistant.dto.CodeSubmissionSummary;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

@Component
public class SubmissionMapper {
    private static final Logger log = LoggerFactory.getLogger(SubmissionMapper.class);

    private final ObjectMapper objectMapper;

    public SubmissionMapper(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    private JsonNode parseJson(String json) {
        if (json == null || json.isBlank()) {
            return null;
        }
        try {
            return objectMapper.readTree(json);
        } catch (JacksonException ex) {
            log.warn("Stored result is not valid JSON: {}", ex.getMessage());
            return null;
        }
    }

    public CodeSubmission toEntity(CodeSubmissionRequest request) {
        CodeSubmission submission = new CodeSubmission();
        submission.setProgrammingLanguage(request.getProgrammingLanguage().trim());
        submission.setSourceCode(request.getSourceCode());
        submission.setProblemDescription(request.getProblemDescription());
        submission.setErrorMessage(request.getErrorMessage());
        return submission;
    }

    public AnalysisResultResponse toResponse(AnalysisResult result) {
        AnalysisResultResponse response = new AnalysisResultResponse();
        response.setId(result.getId());
        response.setAnalysisType(result.getAnalysisType());
        response.setTimeComplexity(result.getTimeComplexity());
        response.setSpaceComplexity(result.getSpaceComplexity());
        response.setQualityScore(result.getQualityScore());
        response.setResult(parseJson(result.getResultJson()));
        response.setCreatedAt(result.getCreatedAt());
        return response;
    }

    public CodeSubmissionResponse toResponse(CodeSubmission submission) {
        CodeSubmissionResponse response = new CodeSubmissionResponse();
        response.setId(submission.getId());
        response.setProgrammingLanguage(submission.getProgrammingLanguage());
        response.setSourceCode(submission.getSourceCode());
        response.setProblemDescription(submission.getProblemDescription());
        response.setErrorMessage(submission.getErrorMessage());
        response.setCreatedAt(submission.getCreatedAt());

        List<AnalysisResultResponse> results = submission.getAnalysisResults()
                .stream()
                .map(this::toResponse)
                .toList();
        response.setAnalysisResults(results);
        return response;
    }
    public CodeSubmissionSummary toSummary(CodeSubmission submission) {
        CodeSubmissionSummary summary = new CodeSubmissionSummary();
        summary.setId(submission.getId());
        summary.setProgrammingLanguage(submission.getProgrammingLanguage());
        summary.setCreatedAt(submission.getCreatedAt());
        summary.setAnalysisCount(submission.getAnalysisResults().size());

        String code = submission.getSourceCode();
        summary.setCodePreview(code.length() > 100 ? code.substring(0, 100) + "..." : code);
        return summary;
    }
}