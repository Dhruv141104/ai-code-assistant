package com.codeassist.ai_code_assistant.dto;

import java.util.List;

public record StatsResponse(
        long totalSubmissions,
        long totalAnalyses,
        Double averageQualityScore,
        List<CountItem> analysesByType,
        List<CountItem> submissionsByLanguage,
        List<CountItem> timeComplexityDistribution) {

}