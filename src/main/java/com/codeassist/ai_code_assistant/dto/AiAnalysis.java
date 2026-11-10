package com.codeassist.ai_code_assistant.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record AiAnalysis(
        Integer qualityScore,
        String timeComplexity,
        String spaceComplexity,
        String summary,
        List<AnalysisIssue> bugs,
        List<AnalysisIssue> qualityIssues,
        List<AnalysisIssue> performanceIssues,
        List<AnalysisIssue> securityIssues,
        List<String> suggestions
) {
    public AiAnalysis {
        bugs = bugs == null ? List.of() : bugs;
        qualityIssues = qualityIssues == null ? List.of() : qualityIssues;
        performanceIssues = performanceIssues == null ? List.of() : performanceIssues;
        securityIssues = securityIssues == null ? List.of() : securityIssues;
        suggestions = suggestions == null ? List.of() : suggestions;
    }
}