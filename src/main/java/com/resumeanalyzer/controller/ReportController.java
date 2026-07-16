package com.resumeanalyzer.controller;

import com.resumeanalyzer.constant.AppConstants;
import com.resumeanalyzer.dto.ResumeAnalysisDto;
import com.resumeanalyzer.response.ApiResponse;
import com.resumeanalyzer.security.CustomUserDetails;
import com.resumeanalyzer.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(AppConstants.REPORT_URL)
@RequiredArgsConstructor
@Tag(name = "Reports", description = "Resume analysis report generation")
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/resume/{resumeId}")
    @Operation(summary = "Generate a comprehensive report for a specific resume")
    public ResponseEntity<ApiResponse<ResumeAnalysisDto>> generateReport(
            @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable String resumeId) {

        ResumeAnalysisDto report = reportService.generateReport(principal.getId(), resumeId);
        return ResponseEntity.ok(ApiResponse.success(report, "Report generated successfully"));
    }
}
