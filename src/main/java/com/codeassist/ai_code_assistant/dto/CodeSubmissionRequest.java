package com.codeassist.ai_code_assistant.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CodeSubmissionRequest {

    @NotBlank(message = "Programming language is required")
    @Size(max = 50, message = "Programming language must be at most 50 characters")
    private String programmingLanguage;

    @NotBlank(message = "Source code must not be empty")
    @Size(max = 20000, message = "Source code must be at most 20000 characters")
    private String sourceCode;

    @Size(max = 2000, message = "Problem description must be at most 2000 characters")
    private String problemDescription;

    @Size(max = 5000, message = "Error message must be at most 5000 characters")
    private String errorMessage;

    public CodeSubmissionRequest() {
    }

    public String getProgrammingLanguage() { return programmingLanguage; }
    public void setProgrammingLanguage(String programmingLanguage) { this.programmingLanguage = programmingLanguage; }

    public String getSourceCode() { return sourceCode; }
    public void setSourceCode(String sourceCode) { this.sourceCode = sourceCode; }

    public String getProblemDescription() { return problemDescription; }
    public void setProblemDescription(String problemDescription) { this.problemDescription = problemDescription; }

    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
}