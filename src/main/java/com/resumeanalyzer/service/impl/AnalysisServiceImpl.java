package com.resumeanalyzer.service.impl;

import com.resumeanalyzer.dto.ResumeAnalysisDto;
import com.resumeanalyzer.entity.Resume;
import com.resumeanalyzer.entity.ResumeAnalysis;
import com.resumeanalyzer.exception.ResumeNotFoundException;
import com.resumeanalyzer.exception.ValidationException;
import com.resumeanalyzer.mapper.ResumeAnalysisMapper;
import com.resumeanalyzer.repository.ResumeAnalysisRepository;
import com.resumeanalyzer.repository.ResumeRepository;
import com.resumeanalyzer.service.AnalysisService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AnalysisServiceImpl implements AnalysisService {

    private final ResumeRepository resumeRepository;
    private final ResumeAnalysisRepository analysisRepository;
    private final ResumeAnalysisMapper analysisMapper;
    private final OpenAIClientService openAIClient;

    @Override
    public ResumeAnalysisDto analyzeResume(String userId, String resumeId) {
        Resume resume = resumeRepository.findByIdAndUserId(resumeId, userId)
                .orElseThrow(() -> new ResumeNotFoundException("id", resumeId));

        if (resume.getExtractedText() == null || resume.getExtractedText().isBlank()) {
            throw new ValidationException("Resume has no extractable text content for analysis");
        }

        // Check if analysis already exists — return cached result
        if (analysisRepository.existsByResumeId(resumeId)) {
            log.info("Returning existing analysis for resumeId={}", resumeId);
            ResumeAnalysis existing = analysisRepository.findByResumeId(resumeId)
                    .orElseThrow();
            return analysisMapper.toDto(existing);
        }

        log.info("Starting AI analysis for resumeId={}, userId={}", resumeId, userId);
        ResumeAnalysis analysis = openAIClient.analyzeResumeText(
                resume.getExtractedText(), userId, resumeId
        );

        ResumeAnalysis saved = analysisRepository.save(analysis);
        log.info("Analysis persisted: analysisId={}, atsScore={}", saved.getId(), saved.getAtsScore());

        return analysisMapper.toDto(saved);
    }

    @Override
    public ResumeAnalysisDto getAnalysis(String userId, String analysisId) {
        ResumeAnalysis analysis = analysisRepository.findByIdAndUserId(analysisId, userId)
                .orElseThrow(() -> new ResumeNotFoundException("Analysis not found with id: " + analysisId));
        return analysisMapper.toDto(analysis);
    }

    @Override
    public ResumeAnalysisDto getAnalysisByResumeId(String userId, String resumeId) {
        ResumeAnalysis analysis = analysisRepository.findByResumeId(resumeId)
                .orElseThrow(() -> new ResumeNotFoundException(
                        "No analysis found for resume: " + resumeId));

        if (!analysis.getUserId().equals(userId)) {
            throw new ResumeNotFoundException("Analysis not found for this user");
        }

        return analysisMapper.toDto(analysis);
    }

    @Override
    public List<ResumeAnalysisDto> getAnalysisHistory(String userId) {
        List<ResumeAnalysis> analyses = analysisRepository.findByUserIdOrderByCreatedAtDesc(userId);
        return analysisMapper.toDtoList(analyses);
    }

    @Override
    public com.resumeanalyzer.dto.TailoredResumeDto tailorResume(String userId, String resumeId, String jobDescription) {
        Resume resume = resumeRepository.findByIdAndUserId(resumeId, userId)
                .orElseThrow(() -> new ResumeNotFoundException("id", resumeId));

        if (resume.getExtractedText() == null || resume.getExtractedText().isBlank()) {
            throw new ValidationException("Resume has no extractable text content for tailoring");
        }

        log.info("Starting AI tailor for resumeId={}, userId={}", resumeId, userId);
        String tailoredContent = openAIClient.tailorResumeText(resume.getExtractedText(), jobDescription);

        return com.resumeanalyzer.dto.TailoredResumeDto.builder()
                .tailoredContent(tailoredContent)
                .build();
    }
}
