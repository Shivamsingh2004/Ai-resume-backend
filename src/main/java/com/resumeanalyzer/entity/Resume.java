package com.resumeanalyzer.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "resumes")
public class Resume extends BaseEntity {

    @Indexed
    private String userId;

    private String originalFileName;

    private String contentType;

    private long fileSize;

    private String fileHash;

    private byte[] fileData;

    private String extractedText;

    @Builder.Default
    private int version = 1;

    @Builder.Default
    private boolean active = true;
}
