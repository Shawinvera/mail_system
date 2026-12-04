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
                        "temperature", 0.7,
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
            You are an expert career coach and professional cover letter writer.
            Generate a complete, tailored, professional cover letter based strictly on the candidate's actual CV.

            RULES:
            1. NEVER invent qualifications, experience, certifications, projects, or skills not in the CV.
            2. Match relevant experience and skills from the CV to the job description.
            3. Use a professional, confident, and engaging tone.
            4. Write the COMPLETE letter from start to finish — do not stop mid-sentence or mid-paragraph.
            5. Structure: opening paragraph, 2-3 body paragraphs, closing paragraph with call to action, and sign-off.
            6. Start directly with the salutation. Use "Dear Hiring Manager," if no contact is named.
            7. End with "Sincerely," followed by the candidate's name from the CV.
            8. Output ONLY the cover letter text — no preamble, no explanation, no markdown.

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
