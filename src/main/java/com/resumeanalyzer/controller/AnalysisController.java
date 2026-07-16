package com.resumeanalyzer.controller;

import com.resumeanalyzer.constant.AppConstants;
import com.resumeanalyzer.dto.ResumeAnalysisDto;
import com.resumeanalyzer.response.ApiResponse;
import com.resumeanalyzer.security.CustomUserDetails;
import com.resumeanalyzer.service.AnalysisService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import jakarta.validation.Valid;
import com.resumeanalyzer.request.TailorRequest;
import com.resumeanalyzer.dto.TailoredResumeDto;
import java.util.List;

@RestController
@RequestMapping(AppConstants.ANALYSIS_URL)
@RequiredArgsConstructor
@Tag(name = "Analysis", description = "AI-powered resume analysis and ATS scoring")
public class AnalysisController {

    private final AnalysisService analysisService;

    @PostMapping("/tailor")
    @Operation(summary = "Tailor a resume to a specific job description")
    public ResponseEntity<ApiResponse<TailoredResumeDto>> tailorResume(
            @AuthenticationPrincipal CustomUserDetails principal,
            @Valid @RequestBody TailorRequest request) {

        TailoredResumeDto tailored = analysisService.tailorResume(principal.getId(), request.getResumeId(), request.getJobDescription());
        return ResponseEntity.ok(ApiResponse.success(tailored, "Resume successfully tailored to JD"));
    }

    @PostMapping("/resume/{resumeId}")
    @Operation(summary = "Trigger AI analysis for a specific resume")
    public ResponseEntity<ApiResponse<ResumeAnalysisDto>> analyzeResume(
            @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable String resumeId) {

        ResumeAnalysisDto analysis = analysisService.analyzeResume(principal.getId(), resumeId);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(analysis, "Resume analysis completed"));
    }

    @GetMapping("/{analysisId}")
    @Operation(summary = "Get a specific analysis result by ID")
    public ResponseEntity<ApiResponse<ResumeAnalysisDto>> getAnalysis(
            @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable String analysisId) {

        ResumeAnalysisDto analysis = analysisService.getAnalysis(principal.getId(), analysisId);
        return ResponseEntity.ok(ApiResponse.success(analysis));
    }

    @GetMapping("/resume/{resumeId}")
    @Operation(summary = "Get the analysis result for a specific resume")
    public ResponseEntity<ApiResponse<ResumeAnalysisDto>> getAnalysisByResumeId(
            @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable String resumeId) {

        ResumeAnalysisDto analysis = analysisService.getAnalysisByResumeId(principal.getId(), resumeId);
        return ResponseEntity.ok(ApiResponse.success(analysis));
    }

    @GetMapping
    @Operation(summary = "Get all analysis results for the authenticated user")
    public ResponseEntity<ApiResponse<List<ResumeAnalysisDto>>> getAnalysisHistory(
            @AuthenticationPrincipal CustomUserDetails principal) {

        List<ResumeAnalysisDto> analyses = analysisService.getAnalysisHistory(principal.getId());
        return ResponseEntity.ok(ApiResponse.success(analyses, "Analysis history retrieved"));
    }
}
