package com.codeassist.ai_code_assistant.dto;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class CodeSubmissionResponse {

    private Long id;
    private String programmingLanguage;
    private String sourceCode;
    private String problemDescription;
    private String errorMessage;
    private LocalDateTime createdAt;
    private List<AnalysisResultResponse> analysisResults = new ArrayList<>();

    public CodeSubmissionResponse() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getProgrammingLanguage() { return programmingLanguage; }
    public void setProgrammingLanguage(String programmingLanguage) { this.programmingLanguage = programmingLanguage; }

    public String getSourceCode() { return sourceCode; }
    public void setSourceCode(String sourceCode) { this.sourceCode = sourceCode; }

    public String getProblemDescription() { return problemDescription; }
    public void setProblemDescription(String problemDescription) { this.problemDescription = problemDescription; }

    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public List<AnalysisResultResponse> getAnalysisResults() { return analysisResults; }
    public void setAnalysisResults(List<AnalysisResultResponse> analysisResults) { this.analysisResults = analysisResults; }
}