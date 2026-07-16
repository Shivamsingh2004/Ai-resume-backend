package com.resumeanalyzer.service;

import com.resumeanalyzer.dto.ResumeAnalysisDto;

import java.util.List;

public interface AnalysisService {

    ResumeAnalysisDto analyzeResume(String userId, String resumeId);

    ResumeAnalysisDto getAnalysis(String userId, String analysisId);

    ResumeAnalysisDto getAnalysisByResumeId(String userId, String resumeId);

    List<ResumeAnalysisDto> getAnalysisHistory(String userId);

    com.resumeanalyzer.dto.TailoredResumeDto tailorResume(String userId, String resumeId, String jobDescription);
}
