package com.resumeanalyzer.service;

import com.resumeanalyzer.dto.ResumeAnalysisDto;

public interface ReportService {

    ResumeAnalysisDto generateReport(String userId, String resumeId);
}
