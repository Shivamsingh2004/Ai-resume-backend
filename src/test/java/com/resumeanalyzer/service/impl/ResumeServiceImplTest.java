package com.resumeanalyzer.service.impl;

import com.resumeanalyzer.dto.ResumeDetailDto;
import com.resumeanalyzer.entity.Resume;
import com.resumeanalyzer.exception.ResumeNotFoundException;
import com.resumeanalyzer.exception.ValidationException;
import com.resumeanalyzer.mapper.ResumeMapper;
import com.resumeanalyzer.repository.ResumeRepository;
import com.resumeanalyzer.util.DocumentTextExtractor;
import com.resumeanalyzer.util.FileHashGenerator;
import com.resumeanalyzer.validation.ResumeFileValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ResumeServiceImplTest {

    @Mock private ResumeRepository resumeRepository;
    @Mock private ResumeMapper resumeMapper;
    @Mock private ResumeFileValidator fileValidator;
    @Mock private DocumentTextExtractor textExtractor;
    @Mock private FileHashGenerator hashGenerator;

    @InjectMocks
    private ResumeServiceImpl resumeService;

    private MockMultipartFile testFile;
    private Resume testResume;

    @BeforeEach
    void setUp() {
        testFile = new MockMultipartFile(
                "file",
                "resume.pdf",
                "application/pdf",
                "dummy pdf content".getBytes()
        );

        testResume = Resume.builder()
                .userId("user-1")
                .originalFileName("resume.pdf")
                .contentType("application/pdf")
                .fileSize(1024L)
                .fileHash("abc123hash")
                .extractedText("Extracted resume text")
                .version(1)
                .active(true)
                .build();
        testResume.setId("resume-1");
    }

    @Nested
    @DisplayName("Upload Resume")
    class UploadTests {

        @Test
        @DisplayName("Should upload resume and return detail DTO")
        void uploadResume_withValidFile_shouldSucceed() {
            ResumeDetailDto expectedDto = ResumeDetailDto.builder()
                    .id("resume-1")
                    .originalFileName("resume.pdf")
                    .version(1)
                    .build();

            doNothing().when(fileValidator).validate(any(MultipartFile.class));
            when(hashGenerator.generateHash(any())).thenReturn("abc123hash");
            when(textExtractor.extractText(any(), anyString())).thenReturn("Extracted text");
            when(resumeRepository.findTopByUserIdAndActiveTrueOrderByVersionDesc("user-1"))
                    .thenReturn(Optional.empty());
            when(resumeRepository.findByUserIdAndActiveTrueOrderByCreatedAtDesc("user-1"))
                    .thenReturn(Collections.emptyList());
            when(resumeRepository.save(any(Resume.class))).thenReturn(testResume);
            when(resumeMapper.toDetailDto(any(Resume.class))).thenReturn(expectedDto);

            ResumeDetailDto result = resumeService.uploadResume("user-1", testFile);

            assertNotNull(result);
            assertEquals("resume-1", result.getId());
            verify(resumeRepository).save(any(Resume.class));
        }

        @Test
        @DisplayName("Should auto-increment version for returning users")
        void uploadResume_withExistingResumes_shouldIncrementVersion() {
            Resume existingResume = Resume.builder().version(2).build();

            doNothing().when(fileValidator).validate(any(MultipartFile.class));
            when(hashGenerator.generateHash(any())).thenReturn("newHash");
            when(textExtractor.extractText(any(), anyString())).thenReturn("Text");
            when(resumeRepository.findTopByUserIdAndActiveTrueOrderByVersionDesc("user-1"))
                    .thenReturn(Optional.of(existingResume));
            when(resumeRepository.findByUserIdAndActiveTrueOrderByCreatedAtDesc("user-1"))
                    .thenReturn(List.of(existingResume));
            when(resumeRepository.save(any(Resume.class))).thenAnswer(inv -> inv.getArgument(0));
            when(resumeMapper.toDetailDto(any(Resume.class))).thenReturn(new ResumeDetailDto());

            resumeService.uploadResume("user-1", testFile);

            verify(resumeRepository, atLeast(1)).save(argThat(r ->
                    r instanceof Resume && ((Resume) r).getVersion() == 3
            ));
        }
    }

    @Nested
    @DisplayName("Get Resume")
    class GetTests {

        @Test
        @DisplayName("Should return resume when found for user")
        void getResume_withValidId_shouldReturnDto() {
            ResumeDetailDto dto = ResumeDetailDto.builder().id("resume-1").build();

            when(resumeRepository.findByIdAndUserId("resume-1", "user-1"))
                    .thenReturn(Optional.of(testResume));
            when(resumeMapper.toDetailDto(testResume)).thenReturn(dto);

            ResumeDetailDto result = resumeService.getResume("user-1", "resume-1");
            assertEquals("resume-1", result.getId());
        }

        @Test
        @DisplayName("Should throw when resume not found for user")
        void getResume_withInvalidId_shouldThrow() {
            when(resumeRepository.findByIdAndUserId("nonexistent", "user-1"))
                    .thenReturn(Optional.empty());

            assertThrows(ResumeNotFoundException.class,
                    () -> resumeService.getResume("user-1", "nonexistent"));
        }
    }

    @Nested
    @DisplayName("Delete Resume")
    class DeleteTests {

        @Test
        @DisplayName("Should delete resume owned by user")
        void deleteResume_withValidOwnership_shouldSucceed() {
            when(resumeRepository.findByIdAndUserId("resume-1", "user-1"))
                    .thenReturn(Optional.of(testResume));

            assertDoesNotThrow(() -> resumeService.deleteResume("user-1", "resume-1"));
            verify(resumeRepository).delete(testResume);
        }
    }

    @Nested
    @DisplayName("Update Resume")
    class UpdateTests {

        @Test
        @DisplayName("Should reject update when file is identical")
        void updateResume_withIdenticalFile_shouldThrowValidation() {
            when(resumeRepository.findByIdAndUserId("resume-1", "user-1"))
                    .thenReturn(Optional.of(testResume));
            doNothing().when(fileValidator).validate(any());
            when(hashGenerator.generateHash(any())).thenReturn("abc123hash"); // same hash

            assertThrows(ValidationException.class,
                    () -> resumeService.updateResume("user-1", "resume-1", testFile));
        }
    }
}
