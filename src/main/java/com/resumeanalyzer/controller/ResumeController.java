package com.resumeanalyzer.controller;

import com.resumeanalyzer.constant.AppConstants;
import com.resumeanalyzer.dto.ResumeDetailDto;
import com.resumeanalyzer.dto.ResumeDto;
import com.resumeanalyzer.response.ApiResponse;
import com.resumeanalyzer.security.CustomUserDetails;
import com.resumeanalyzer.service.ResumeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping(AppConstants.RESUMES_URL)
@RequiredArgsConstructor
@Tag(name = "Resumes", description = "Resume upload, retrieval, versioning, and management")
public class ResumeController {

    private final ResumeService resumeService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload a new resume (PDF or DOCX, max 5MB)")
    public ResponseEntity<ApiResponse<ResumeDetailDto>> uploadResume(
            @AuthenticationPrincipal CustomUserDetails principal,
            @RequestParam("file") MultipartFile file) {

        ResumeDetailDto resume = resumeService.uploadResume(principal.getId(), file);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(resume, "Resume uploaded successfully"));
    }

    @PutMapping(value = "/{resumeId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Update an existing resume with a new file version")
    public ResponseEntity<ApiResponse<ResumeDetailDto>> updateResume(
            @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable String resumeId,
            @RequestParam("file") MultipartFile file) {

        ResumeDetailDto resume = resumeService.updateResume(principal.getId(), resumeId, file);
        return ResponseEntity.ok(ApiResponse.success(resume, "Resume updated successfully"));
    }

    @GetMapping("/{resumeId}")
    @Operation(summary = "Get a specific resume by ID")
    public ResponseEntity<ApiResponse<ResumeDetailDto>> getResume(
            @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable String resumeId) {

        ResumeDetailDto resume = resumeService.getResume(principal.getId(), resumeId);
        return ResponseEntity.ok(ApiResponse.success(resume, "Resume retrieved successfully"));
    }

    @GetMapping
    @Operation(summary = "Get the full resume history for the authenticated user")
    public ResponseEntity<ApiResponse<List<ResumeDto>>> getResumeHistory(
            @AuthenticationPrincipal CustomUserDetails principal) {

        List<ResumeDto> resumes = resumeService.getResumeHistory(principal.getId());
        return ResponseEntity.ok(ApiResponse.success(resumes, "Resume history retrieved"));
    }

    @GetMapping("/latest")
    @Operation(summary = "Get the latest active resume for the authenticated user")
    public ResponseEntity<ApiResponse<ResumeDetailDto>> getLatestResume(
            @AuthenticationPrincipal CustomUserDetails principal) {

        ResumeDetailDto resume = resumeService.getLatestResume(principal.getId());
        return ResponseEntity.ok(ApiResponse.success(resume, "Latest resume retrieved"));
    }

    @DeleteMapping("/{resumeId}")
    @Operation(summary = "Delete a specific resume")
    public ResponseEntity<ApiResponse<Void>> deleteResume(
            @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable String resumeId) {

        resumeService.deleteResume(principal.getId(), resumeId);
        return ResponseEntity.ok(ApiResponse.success("Resume deleted successfully"));
    }
}
