package com.resumeanalyzer.service;

import com.resumeanalyzer.dto.ResumeDetailDto;
import com.resumeanalyzer.dto.ResumeDto;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface ResumeService {

    ResumeDetailDto uploadResume(String userId, MultipartFile file);

    ResumeDetailDto updateResume(String userId, String resumeId, MultipartFile file);

    ResumeDetailDto getResume(String userId, String resumeId);

    List<ResumeDto> getResumeHistory(String userId);

    void deleteResume(String userId, String resumeId);

    ResumeDetailDto getLatestResume(String userId);
}
