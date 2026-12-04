package com.mailflow.api.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

/**
 * Uses Google Gemini to generate a tailored cover letter
 * based on the user's CV and a job description.
 */
@Service
public class AiCoverLetterService {

    private static final Logger log = LoggerFactory.getLogger(AiCoverLetterService.class);

    private static final String GEMINI_BASE_URL =
            "https://generativelanguage.googleapis.com/v1beta/models/";

    private final String apiKey;
    private final String model;
    private final RestClient restClient;

    public AiCoverLetterService(
            @Value("${gemini.api-key:}") String apiKey,
            @Value("${gemini.model:gemini-3.5-flash-lite}") String model) {
        this.apiKey = apiKey;
        this.model = model;
        this.restClient = RestClient.create();
    }

    public String generateCoverLetter(String cvText, String jobDescription, String company, String position) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException(
                    "Gemini API key is not configured. Please set the GEMINI_API_KEY environment variable.");
        }

        String prompt = buildPrompt(cvText, jobDescription, company, position);

        Map<String, Object> requestBody = Map.of(
                "contents", List.of(
                        Map.of("parts", List.of(
                                Map.of("text", prompt)
                        ))
                ),
                "generationConfig", Map.of(
                        "temperature", 0.4,
                        "maxOutputTokens", 2048
                )
        );

        try {
            log.info("Generating cover letter for position: {} at {}", position, company);

            GeminiResponse response = restClient.post()
                    .uri(GEMINI_BASE_URL + model + ":generateContent?key=" + apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(requestBody)
                    .retrieve()
                    .body(GeminiResponse.class);

            if (response == null
                    || response.candidates() == null
                    || response.candidates().isEmpty()) {
                throw new IllegalStateException("Gemini returned an empty response.");
            }

            String text = response.candidates().get(0)
                    .content()
                    .parts().get(0)
                    .text()
                    .strip();

            log.info("Cover letter generated successfully.");
            return text;

        } catch (IllegalStateException e) {
            throw e;
        } catch (Exception e) {
            log.error("Gemini API call failed", e);
            throw new IllegalStateException("AI service failed: " + e.getMessage(), e);
        }
    }

    private String buildPrompt(String cvText, String jobDescription, String company, String position) {
        return """
            You are a professional cover letter writer. Write a concise, complete cover letter.

            STRICT RULES:
            1. Length: exactly 3 paragraphs, 250-320 words total. No more, no less.
            2. NEVER invent skills, experience, or qualifications not present in the CV.
            3. Only highlight skills and experience from the CV that directly match the job description.
            4. Be specific — name the actual technologies, tools, and achievements from the CV.
            5. No filler phrases like "I am a hard worker" or "I am passionate". Use facts only.
            6. Always end with this exact closing:

               Yours sincerely,
               [Candidate full name from CV]

            STRUCTURE:
            - Paragraph 1 (2-3 sentences): State the role and company, and your strongest matching qualification.
            - Paragraph 2 (4-5 sentences): Match your top 3-4 specific skills/experiences from the CV to the job requirements. Name technologies, tools, and measurable achievements.
            - Paragraph 3 (2-3 sentences): Express genuine interest in this specific company, and invite them to review your application.
            - Closing: "Yours sincerely," then the candidate's full name.

            Start directly with "Dear Hiring Manager," — no address, no date, no subject line.
            Output ONLY the cover letter. No explanations, no markdown, no extra text.

            CANDIDATE CV:
            ---
            %s
            ---

            JOB: %s at %s
            JOB DESCRIPTION:
            ---
            %s
            ---
            """.formatted(cvText, position, company, jobDescription);
    }

    // ── Response records ──────────────────────────────────────────────────────

    record GeminiResponse(List<Candidate> candidates) {}
    record Candidate(Content content) {}
    record Content(List<Part> parts) {}
    record Part(String text) {}
}
