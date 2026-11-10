package com.codeassist.ai_code_assistant.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record AiDebugResult(
        String errorExplanation,
        String possibleCause,
        String problematicSection,
        String suggestedFix,
        String fixedCode,
        String whyFixWorks
) { }