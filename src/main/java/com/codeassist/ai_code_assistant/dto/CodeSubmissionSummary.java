package com.codeassist.ai_code_assistant.dto;

import java.time.LocalDateTime;

public class CodeSubmissionSummary {

    private Long id;
    private String programmingLanguage;
    private String codePreview;
    private int analysisCount;
    private LocalDateTime createdAt;

    public CodeSubmissionSummary() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getProgrammingLanguage() { return programmingLanguage; }
    public void setProgrammingLanguage(String programmingLanguage) { this.programmingLanguage = programmingLanguage; }

    public String getCodePreview() { return codePreview; }
    public void setCodePreview(String codePreview) { this.codePreview = codePreview; }

    public int getAnalysisCount() { return analysisCount; }
    public void setAnalysisCount(int analysisCount) { this.analysisCount = analysisCount; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}