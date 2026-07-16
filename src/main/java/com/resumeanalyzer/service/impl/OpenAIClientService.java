package com.resumeanalyzer.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.resumeanalyzer.entity.ResumeAnalysis;
import com.resumeanalyzer.exception.AIServiceException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class OpenAIClientService {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Value("${app.openai.api-key}")
    private String apiKey;

    @Value("${app.openai.api-url}")
    private String apiUrl;

    @Value("${app.openai.model}")
    private String model;

    public ResumeAnalysis analyzeResumeText(String resumeText, String userId, String resumeId) {
        String prompt = buildAnalysisPrompt(resumeText);
        JsonNode responseNode = sendChatCompletion(prompt);

        String content = extractContentFromResponse(responseNode);
        JsonNode usageNode = responseNode.path("usage");

        ResumeAnalysis analysis = parseAnalysisFromContent(content);
        analysis.setUserId(userId);
        analysis.setResumeId(resumeId);
        analysis.setPromptTokens(usageNode.path("prompt_tokens").asInt(0));
        analysis.setCompletionTokens(usageNode.path("completion_tokens").asInt(0));
        analysis.setTotalTokens(usageNode.path("total_tokens").asInt(0));

        log.info("AI analysis completed for resumeId={}, tokens used={}", resumeId, analysis.getTotalTokens());
        return analysis;
    }

    public String tailorResumeText(String resumeText, String jobDescription) {
        String prompt = buildTailorPrompt(resumeText, jobDescription);
        JsonNode responseNode = sendChatCompletion(prompt);
        String content = extractContentFromResponse(responseNode);
        
        try {
            JsonNode node = objectMapper.readTree(content);
            return node.path("tailoredContent").asText("");
        } catch (JsonProcessingException ex) {
            log.error("Failed to parse AI tailor content: {}", ex.getMessage());
            throw new AIServiceException("Failed to parse tailored result from AI service", ex);
        }
    }

    private JsonNode sendChatCompletion(String prompt) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);

        Map<String, Object> requestBody = Map.of(
                "model", model,
                "messages", List.of(
                        Map.of("role", "system", "content", getSystemPrompt()),
                        Map.of("role", "user", "content", prompt)
                ),
                "temperature", 0.3,
                "response_format", Map.of("type", "json_object")
        );

        try {
            String jsonBody = objectMapper.writeValueAsString(requestBody);
            HttpEntity<String> entity = new HttpEntity<>(jsonBody, headers);

            log.debug("Sending analysis request to OpenAI API");
            ResponseEntity<String> response = restTemplate.postForEntity(apiUrl, entity, String.class);

            if (response.getBody() == null) {
                throw new AIServiceException("Empty response received from OpenAI API");
            }

            return objectMapper.readTree(response.getBody());
        } catch (RestClientException ex) {
            log.error("OpenAI API request failed: {}", ex.getMessage());
            throw new AIServiceException("Failed to communicate with AI service", ex);
        } catch (JsonProcessingException ex) {
            log.error("Failed to process OpenAI response: {}", ex.getMessage());
            throw new AIServiceException("Failed to parse AI service response", ex);
        }
    }

    private String extractContentFromResponse(JsonNode responseNode) {
        JsonNode choicesNode = responseNode.path("choices");
        if (choicesNode.isMissingNode() || choicesNode.isEmpty()) {
            throw new AIServiceException("No analysis result returned from AI service");
        }
        return choicesNode.get(0).path("message").path("content").asText();
    }

    private ResumeAnalysis parseAnalysisFromContent(String content) {
        try {
            JsonNode node = objectMapper.readTree(content);
            return ResumeAnalysis.builder()
                    .atsScore(node.path("atsScore").asInt(0))
                    .grammarAssessment(node.path("grammarAssessment").asText(""))
                    .formattingAssessment(node.path("formattingAssessment").asText(""))
                    .professionalSummaryReview(node.path("professionalSummaryReview").asText(""))
                    .experienceReview(node.path("experienceReview").asText(""))
                    .projectsReview(node.path("projectsReview").asText(""))
                    .skillsReview(node.path("skillsReview").asText(""))
                    .missingKeywords(parseStringList(node.path("missingKeywords")))
                    .weaknesses(parseStringList(node.path("weaknesses")))
                    .strengths(parseStringList(node.path("strengths")))
                    .improvementSuggestions(parseStringList(node.path("improvementSuggestions")))
                    .resumeRewriteSuggestion(node.path("resumeRewriteSuggestion").asText(""))
                    .coverLetterPrompt(node.path("coverLetterPrompt").asText(""))
                    .interviewQuestions(parseStringList(node.path("interviewQuestions")))
                    .build();
        } catch (JsonProcessingException ex) {
            log.error("Failed to parse AI analysis content: {}", ex.getMessage());
            throw new AIServiceException("Failed to parse analysis result from AI service", ex);
        }
    }

    private List<String> parseStringList(JsonNode node) {
        if (node.isMissingNode() || !node.isArray()) {
            return Collections.emptyList();
        }
        List<String> result = new ArrayList<>();
        node.forEach(item -> result.add(item.asText()));
        return result;
    }

    private String getSystemPrompt() {
        return """
                You are an expert resume analyst and career advisor. Analyze the provided resume text \
                and return a comprehensive analysis in JSON format. Be thorough, specific, and actionable \
                in your assessments. Score the ATS compatibility from 0 to 100 based on industry standards.
                """;
    }

    private String buildAnalysisPrompt(String resumeText) {
        return """
                Analyze the following resume and return a JSON object with exactly these fields:
                
                {
                  "atsScore": <integer 0-100>,
                  "grammarAssessment": "<detailed grammar and language review>",
                  "formattingAssessment": "<formatting and structure review>",
                  "professionalSummaryReview": "<review of the professional summary/objective>",
                  "experienceReview": "<review of work experience section>",
                  "projectsReview": "<review of projects section>",
                  "skillsReview": "<review of skills section>",
                  "missingKeywords": ["<keyword1>", "<keyword2>", ...],
                  "weaknesses": ["<weakness1>", "<weakness2>", ...],
                  "strengths": ["<strength1>", "<strength2>", ...],
                  "improvementSuggestions": ["<suggestion1>", "<suggestion2>", ...],
                  "resumeRewriteSuggestion": "<a fully rewritten and improved version of the resume>",
                  "coverLetterPrompt": "<a tailored cover letter template prompt>",
                  "interviewQuestions": ["<question1>", "<question2>", ...]
                }
                
                Resume text:
                ---
                %s
                ---
                
        Return ONLY the JSON object, no additional text.
                """.formatted(resumeText);
    }

    private String buildTailorPrompt(String resumeText, String jobDescription) {
        return """
                You are an expert resume writer. Rewrite the provided resume to be a 100%% match for the provided Job Description (JD).
                Ensure that you naturally integrate key terms, skills, and qualifications from the JD into the resume's experience and summary sections.
                Do not invent new jobs, but emphasize the relevant aspects of their existing experience.
                Format the final tailored resume nicely (using Markdown).
                
                Return a JSON object with exactly this field:
                
                {
                  "tailoredContent": "<markdown string of the tailored resume>"
                }
                
                Job Description:
                ---
                %s
                ---
                
                Resume text:
                ---
                %s
                ---
                
                Return ONLY the JSON object, no additional text.
                """.formatted(jobDescription, resumeText);
    }
}
