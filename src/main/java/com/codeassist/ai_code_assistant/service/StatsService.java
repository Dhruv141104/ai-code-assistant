package com.codeassist.ai_code_assistant.service;

import com.codeassist.ai_code_assistant.dto.StatsResponse;
import com.codeassist.ai_code_assistant.repository.AnalysisResultRepository;
import com.codeassist.ai_code_assistant.repository.CodeSubmissionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StatsService {

    private final CodeSubmissionRepository submissionRepository;
    private final AnalysisResultRepository resultRepository;

    public StatsService(CodeSubmissionRepository submissionRepository,
                        AnalysisResultRepository resultRepository) {
        this.submissionRepository = submissionRepository;
        this.resultRepository = resultRepository;
    }

    @Transactional(readOnly = true)
    public StatsResponse getStats() {
        Double average = resultRepository.findAverageQualityScore();
        Double roundedAverage = average == null ? null : Math.round(average * 10) / 10.0;

        return new StatsResponse(
                submissionRepository.count(),
                resultRepository.count(),
                roundedAverage,
                resultRepository.countByAnalysisType(),
                submissionRepository.countByProgrammingLanguage(),
                resultRepository.countByTimeComplexity()
        );
    }
}