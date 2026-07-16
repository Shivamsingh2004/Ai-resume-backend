package com.resumeanalyzer.service.impl;

import com.resumeanalyzer.dto.ResumeAnalysisDto;
import com.resumeanalyzer.service.AnalysisService;
import com.resumeanalyzer.service.ReportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private final AnalysisService analysisService;

    @Override
    public ResumeAnalysisDto generateReport(String userId, String resumeId) {
        // For now, a report delegates to the analysis service.
        // This can be extended to include PDF report generation,
        // comparative analysis across versions, or aggregated scoring.
        log.info("Generating report for userId={}, resumeId={}", userId, resumeId);
        return analysisService.analyzeResume(userId, resumeId);
    }
}
