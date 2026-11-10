package com.codeassist.ai_code_assistant.repository;

import com.codeassist.ai_code_assistant.entity.CodeSubmission;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

import com.codeassist.ai_code_assistant.dto.CountItem;
import org.springframework.data.jpa.repository.Query;

public interface CodeSubmissionRepository extends JpaRepository<CodeSubmission, Long> {

    List<CodeSubmission> findAllByOrderByCreatedAtDesc();
    List<CodeSubmission> findByProgrammingLanguageIgnoreCaseOrderByCreatedAtDesc(String programmingLanguage);

    @Query("select new com.codeassist.ai_code_assistant.dto.CountItem(s.programmingLanguage, count(s)) "
            + "from CodeSubmission s group by s.programmingLanguage order by count(s) desc")
    List<CountItem> countByProgrammingLanguage();
}