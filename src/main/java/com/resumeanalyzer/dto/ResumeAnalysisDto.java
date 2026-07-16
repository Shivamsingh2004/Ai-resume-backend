package com.resumeanalyzer.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResumeAnalysisDto {

    private String id;
    private String userId;
    private String resumeId;

    private int atsScore;
    private String grammarAssessment;
    private String formattingAssessment;
    private String professionalSummaryReview;
    private String experienceReview;
    private String projectsReview;
    private String skillsReview;

    private List<String> missingKeywords;
    private List<String> weaknesses;
    private List<String> strengths;
    private List<String> improvementSuggestions;

    private String resumeRewriteSuggestion;
    private String coverLetterPrompt;
    private List<String> interviewQuestions;

    private int promptTokens;
    private int completionTokens;
    private int totalTokens;

    private Instant createdAt;
}
