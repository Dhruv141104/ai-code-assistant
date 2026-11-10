package com.codeassist.ai_code_assistant.service;

import com.codeassist.ai_code_assistant.dto.CodeSubmissionRequest;
import com.codeassist.ai_code_assistant.dto.CodeSubmissionResponse;
import com.codeassist.ai_code_assistant.entity.CodeSubmission;
import com.codeassist.ai_code_assistant.exception.ResourceNotFoundException;
import com.codeassist.ai_code_assistant.repository.CodeSubmissionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.codeassist.ai_code_assistant.dto.CodeSubmissionSummary;

import java.util.List;

@Service
public class CodeSubmissionService {

    private final CodeSubmissionRepository submissionRepository;
    private final SubmissionMapper mapper;

    public CodeSubmissionService(CodeSubmissionRepository submissionRepository,
                                 SubmissionMapper mapper) {
        this.submissionRepository = submissionRepository;
        this.mapper = mapper;
    }

    @Transactional
    public CodeSubmissionResponse createSubmission(CodeSubmissionRequest request) {
        CodeSubmission entity = mapper.toEntity(request);
        CodeSubmission saved = submissionRepository.save(entity);
        return mapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public CodeSubmissionResponse getSubmissionById(Long id) {
        CodeSubmission submission = submissionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Submission not found with id: " + id));
        return mapper.toResponse(submission);
    }

    @Transactional(readOnly = true)
    public List<CodeSubmissionSummary> getAllSubmissions(String language) {
        List<CodeSubmission> submissions;
        if (language == null || language.isBlank()) {
            submissions = submissionRepository.findAllByOrderByCreatedAtDesc();
        } else {
            submissions = submissionRepository
                    .findByProgrammingLanguageIgnoreCaseOrderByCreatedAtDesc(language.trim());
        }
        return submissions.stream()
                .map(mapper::toSummary)
                .toList();
    }
    @Transactional
    public void deleteSubmission(Long id) {
        CodeSubmission submission = submissionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Submission not found with id: " + id));
        submissionRepository.delete(submission);
    }
}
