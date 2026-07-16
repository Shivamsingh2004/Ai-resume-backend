package com.resumeanalyzer.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TailorRequest {

    @NotBlank(message = "Resume ID is required")
    private String resumeId;

    @NotBlank(message = "Job Description is required")
    private String jobDescription;
}
