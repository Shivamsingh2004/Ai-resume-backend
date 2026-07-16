package com.resumeanalyzer.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "resume_analysis")
public class ResumeAnalysis extends BaseEntity {

    @Indexed
    private String userId;

    @Indexed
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
}
