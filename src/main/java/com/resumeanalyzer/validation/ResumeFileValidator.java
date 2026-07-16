package com.resumeanalyzer.validation;

import com.resumeanalyzer.constant.AppConstants;
import com.resumeanalyzer.exception.ValidationException;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.util.Set;

@Component
public class ResumeFileValidator {

    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "application/pdf",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
    );

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("pdf", "docx");

    public void validate(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ValidationException("Resume file is required");
        }

        validateFileSize(file);
        validateContentType(file);
        validateFileExtension(file);
    }

    private void validateFileSize(MultipartFile file) {
        if (file.getSize() > AppConstants.MAX_FILE_SIZE_BYTES) {
            throw new ValidationException(
                    String.format("File size exceeds the maximum allowed limit of %d MB",
                            AppConstants.MAX_FILE_SIZE_BYTES / (1024 * 1024))
            );
        }
    }

    private void validateContentType(MultipartFile file) {
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType)) {
            throw new ValidationException("Only PDF and DOCX files are accepted. Received: " + contentType);
        }
    }

    private void validateFileExtension(MultipartFile file) {
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || originalFilename.isBlank()) {
            throw new ValidationException("File name is missing");
        }

        String extension = originalFilename.substring(originalFilename.lastIndexOf('.') + 1).toLowerCase();
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new ValidationException("Unsupported file extension: ." + extension + ". Only .pdf and .docx are allowed.");
        }
    }
}
