package com.codeassist.ai_code_assistant.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record AiOptimizationResult(
        String identifiedProblem,
        String optimizedApproach,
        String optimizedCode,
        String originalTimeComplexity,
        String optimizedTimeComplexity,
        String originalSpaceComplexity,
        String optimizedSpaceComplexity,
        String explanation
) { }