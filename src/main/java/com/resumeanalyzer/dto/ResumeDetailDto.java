package com.resumeanalyzer.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResumeDetailDto {

    private String id;
    private String userId;
    private String originalFileName;
    private String contentType;
    private long fileSize;
    private String fileHash;
    private String extractedText;
    private int version;
    private boolean active;
    private Instant createdAt;
    private Instant updatedAt;
}
