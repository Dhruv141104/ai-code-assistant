package com.codeassist.ai_code_assistant.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record AnalysisIssue(String title, String description, String severity) { }