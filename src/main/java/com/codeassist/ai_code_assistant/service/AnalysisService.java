package com.codeassist.ai_code_assistant.service;

import com.codeassist.ai_code_assistant.client.GeminiClient;
import com.codeassist.ai_code_assistant.dto.AiAnalysis;
import com.codeassist.ai_code_assistant.dto.AiDebugResult;
import com.codeassist.ai_code_assistant.dto.AnalysisResultResponse;
import com.codeassist.ai_code_assistant.entity.AnalysisResult;
import com.codeassist.ai_code_assistant.entity.CodeSubmission;
import com.codeassist.ai_code_assistant.exception.AiServiceException;
import com.codeassist.ai_code_assistant.exception.ResourceNotFoundException;
import com.codeassist.ai_code_assistant.repository.AnalysisResultRepository;
import com.codeassist.ai_code_assistant.repository.CodeSubmissionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import com.codeassist.ai_code_assistant.dto.AiOptimizationResult;

@Service
public class AnalysisService {

    private static final Logger log = LoggerFactory.getLogger(AnalysisService.class);
    private static final String TYPE_ANALYSIS = "ANALYSIS";
    private static final String TYPE_DEBUG = "DEBUG";
    private static final String TYPE_OPTIMIZATION = "OPTIMIZATION";

    private final CodeSubmissionRepository submissionRepository;
    private final AnalysisResultRepository resultRepository;
    private final GeminiClient geminiClient;
    private final PromptBuilder promptBuilder;
    private final SubmissionMapper mapper;
    private final ObjectMapper objectMapper;

    public AnalysisService(CodeSubmissionRepository submissionRepository,
                           AnalysisResultRepository resultRepository,
                           GeminiClient geminiClient,
                           PromptBuilder promptBuilder,
                           SubmissionMapper mapper,
                           ObjectMapper objectMapper) {
        this.submissionRepository = submissionRepository;
        this.resultRepository = resultRepository;
        this.geminiClient = geminiClient;
        this.promptBuilder = promptBuilder;
        this.mapper = mapper;
        this.objectMapper = objectMapper;
    }

    public AnalysisResultResponse analyzeAndSave(Long submissionId) {
        CodeSubmission submission = findSubmission(submissionId);

        String userMessage = promptBuilder.buildUserMessage(submission);
        String rawJson = geminiClient.generateJson(PromptBuilder.ANALYSIS_SYSTEM_PROMPT, userMessage);
        AiAnalysis analysis = parse(rawJson, AiAnalysis.class);

        AnalysisResult result = new AnalysisResult();
        result.setSubmission(submission);
        result.setAnalysisType(TYPE_ANALYSIS);
        result.setTimeComplexity(truncate(analysis.timeComplexity(), 50));
        result.setSpaceComplexity(truncate(analysis.spaceComplexity(), 50));
        result.setQualityScore(clampScore(analysis.qualityScore()));
        result.setResultJson(toJson(analysis));

        return mapper.toResponse(resultRepository.save(result));
    }

    public AnalysisResultResponse debugAndSave(Long submissionId) {
        CodeSubmission submission = findSubmission(submissionId);

        String userMessage = promptBuilder.buildDebugUserMessage(submission);
        String rawJson = geminiClient.generateJson(PromptBuilder.DEBUG_SYSTEM_PROMPT, userMessage);
        AiDebugResult debug = parse(rawJson, AiDebugResult.class);

        if (debug.errorExplanation() == null && debug.fixedCode() == null) {
            throw new AiServiceException(HttpStatus.BAD_GATEWAY,
                    "The AI returned an incomplete answer. Please try again.");
        }

        AnalysisResult result = new AnalysisResult();
        result.setSubmission(submission);
        result.setAnalysisType(TYPE_DEBUG);
        result.setResultJson(toJson(debug));

        return mapper.toResponse(resultRepository.save(result));
    }

    public AnalysisResultResponse optimizeAndSave(Long submissionId) {
        CodeSubmission submission = findSubmission(submissionId);

        String userMessage = promptBuilder.buildUserMessage(submission);
        String rawJson = geminiClient.generateJson(PromptBuilder.OPTIMIZATION_SYSTEM_PROMPT, userMessage);
        AiOptimizationResult optimization = parse(rawJson, AiOptimizationResult.class);

        if (optimization.optimizedCode() == null && optimization.explanation() == null) {
            throw new AiServiceException(HttpStatus.BAD_GATEWAY,
                    "The AI returned an incomplete answer. Please try again.");
        }

        AnalysisResult result = new AnalysisResult();
        result.setSubmission(submission);
        result.setAnalysisType(TYPE_OPTIMIZATION);
        result.setTimeComplexity(truncate(optimization.optimizedTimeComplexity(), 50));
        result.setSpaceComplexity(truncate(optimization.optimizedSpaceComplexity(), 50));
        result.setResultJson(toJson(optimization));

        return mapper.toResponse(resultRepository.save(result));
    }

    private CodeSubmission findSubmission(Long id) {
        return submissionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Submission not found with id: " + id));
    }

    private <T> T parse(String rawJson, Class<T> type) {
        String json = stripCodeFences(rawJson);
        try {
            return objectMapper.readValue(json, type);
        } catch (JacksonException ex) {
            log.warn("Could not parse AI answer: {}", rawJson, ex);
            throw new AiServiceException(HttpStatus.BAD_GATEWAY,
                    "The AI returned an answer in an unexpected format. Please try again.", ex);
        }
    }

    private String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JacksonException ex) {
            throw new AiServiceException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Could not store the result.", ex);
        }
    }

    private String truncate(String value, int maxLength) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.length() <= maxLength ? trimmed : trimmed.substring(0, maxLength);
    }

    private Integer clampScore(Integer score) {
        if (score == null) {
            return null;
        }
        return Math.max(0, Math.min(100, score));
    }

    // Models sometimes wrap JSON in ```json ... ``` even when told not to
    private String stripCodeFences(String text) {
        String t = text.trim();
        if (t.startsWith("```")) {
            int firstNewline = t.indexOf('\n');
            if (firstNewline != -1) {
                t = t.substring(firstNewline + 1);
            }
            if (t.endsWith("```")) {
                t = t.substring(0, t.length() - 3);
            }
        }
        return t.trim();
    }
}