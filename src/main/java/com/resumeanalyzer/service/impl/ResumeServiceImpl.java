package com.resumeanalyzer.service.impl;

import com.resumeanalyzer.dto.ResumeDetailDto;
import com.resumeanalyzer.dto.ResumeDto;
import com.resumeanalyzer.entity.Resume;
import com.resumeanalyzer.exception.ResumeNotFoundException;
import com.resumeanalyzer.exception.ValidationException;
import com.resumeanalyzer.mapper.ResumeMapper;
import com.resumeanalyzer.repository.ResumeRepository;
import com.resumeanalyzer.service.ResumeService;
import com.resumeanalyzer.util.DocumentTextExtractor;
import com.resumeanalyzer.util.FileHashGenerator;
import com.resumeanalyzer.validation.ResumeFileValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ResumeServiceImpl implements ResumeService {

    private final ResumeRepository resumeRepository;
    private final ResumeMapper resumeMapper;
    private final ResumeFileValidator fileValidator;
    private final DocumentTextExtractor textExtractor;
    private final FileHashGenerator hashGenerator;

    @Override
    public ResumeDetailDto uploadResume(String userId, MultipartFile file) {
        fileValidator.validate(file);

        byte[] fileData = readFileBytes(file);
        String fileHash = hashGenerator.generateHash(fileData);
        String extractedText = textExtractor.extractText(fileData, file.getContentType());
        int nextVersion = determineNextVersion(userId);

        Resume resume = Resume.builder()
                .userId(userId)
                .originalFileName(file.getOriginalFilename())
                .contentType(file.getContentType())
                .fileSize(file.getSize())
                .fileHash(fileHash)
                .fileData(fileData)
                .extractedText(extractedText)
                .version(nextVersion)
                .active(true)
                .build();

        // Deactivate previous active resumes
        deactivatePreviousResumes(userId);

        Resume saved = resumeRepository.save(resume);
        log.info("Resume uploaded for userId={}, version={}, hash={}", userId, nextVersion, fileHash.substring(0, Math.min(fileHash.length(), 16)));
        return resumeMapper.toDetailDto(saved);
    }

    @Override
    public ResumeDetailDto updateResume(String userId, String resumeId, MultipartFile file) {
        Resume existing = findResumeForUser(userId, resumeId);
        fileValidator.validate(file);

        byte[] fileData = readFileBytes(file);
        String newHash = hashGenerator.generateHash(fileData);

        if (newHash.equals(existing.getFileHash())) {
            throw new ValidationException("The uploaded file is identical to the current version");
        }

        // Mark old version as inactive, then create a new version
        existing.setActive(false);
        resumeRepository.save(existing);

        return uploadResume(userId, file);
    }

    @Override
    public ResumeDetailDto getResume(String userId, String resumeId) {
        Resume resume = findResumeForUser(userId, resumeId);
        return resumeMapper.toDetailDto(resume);
    }

    @Override
    public List<ResumeDto> getResumeHistory(String userId) {
        List<Resume> resumes = resumeRepository.findByUserIdOrderByCreatedAtDesc(userId);
        return resumeMapper.toDtoList(resumes);
    }

    @Override
    public void deleteResume(String userId, String resumeId) {
        Resume resume = findResumeForUser(userId, resumeId);
        resumeRepository.delete(resume);
        log.info("Resume deleted: id={}, userId={}", resumeId, userId);
    }

    @Override
    public ResumeDetailDto getLatestResume(String userId) {
        Resume resume = resumeRepository.findTopByUserIdAndActiveTrueOrderByVersionDesc(userId)
                .orElseThrow(() -> new ResumeNotFoundException("No active resume found for user"));
        return resumeMapper.toDetailDto(resume);
    }

    // ── Private helpers ──────────────────────────────────────────

    private Resume findResumeForUser(String userId, String resumeId) {
        return resumeRepository.findByIdAndUserId(resumeId, userId)
                .orElseThrow(() -> new ResumeNotFoundException("id", resumeId));
    }

    private int determineNextVersion(String userId) {
        return resumeRepository.findTopByUserIdAndActiveTrueOrderByVersionDesc(userId)
                .map(r -> r.getVersion() + 1)
                .orElse(1);
    }

    private void deactivatePreviousResumes(String userId) {
        List<Resume> activeResumes = resumeRepository.findByUserIdAndActiveTrueOrderByCreatedAtDesc(userId);
        activeResumes.forEach(r -> {
            r.setActive(false);
            resumeRepository.save(r);
        });
    }

    private byte[] readFileBytes(MultipartFile file) {
        try {
            return file.getBytes();
        } catch (IOException ex) {
            log.error("Failed to read uploaded file: {}", ex.getMessage());
            throw new com.resumeanalyzer.exception.StorageException("Failed to process uploaded file", ex);
        }
    }
}
