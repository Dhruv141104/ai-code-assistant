package com.codeassist.ai_code_assistant.repository;

import com.codeassist.ai_code_assistant.entity.AnalysisResult;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import com.codeassist.ai_code_assistant.dto.CountItem;
import org.springframework.data.jpa.repository.Query;
public interface AnalysisResultRepository extends JpaRepository<AnalysisResult, Long> {

    List<AnalysisResult> findBySubmissionIdOrderByCreatedAtDesc(Long submissionId);
    @Query("select avg(r.qualityScore) from AnalysisResult r "
            + "where r.analysisType = 'ANALYSIS' and r.qualityScore is not null")
    Double findAverageQualityScore();

    @Query("select new com.codeassist.ai_code_assistant.dto.CountItem(r.analysisType, count(r)) "
            + "from AnalysisResult r group by r.analysisType order by count(r) desc")
    List<CountItem> countByAnalysisType();

    @Query("select new com.codeassist.ai_code_assistant.dto.CountItem(r.timeComplexity, count(r)) "
            + "from AnalysisResult r "
            + "where r.analysisType = 'ANALYSIS' and r.timeComplexity is not null "
            + "group by r.timeComplexity order by count(r) desc")
    List<CountItem> countByTimeComplexity();
}