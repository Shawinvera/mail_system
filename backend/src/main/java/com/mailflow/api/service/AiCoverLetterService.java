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

    // Gemini free tier has an 8,192 input token limit.
    // We truncate the CV to 3,000 chars and the job description to 2,000 chars
    // to leave enough room for the prompt instructions and the full output.
    private static final int MAX_CV_CHARS  = 3000;
    private static final int MAX_JD_CHARS  = 2000;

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

    public String generateCoverLetter(String cvText, String jobDescription,
                                      String company, String position) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException(
                    "Gemini API key is not configured. Please set the GEMINI_API_KEY environment variable.");
        }

        // Trim inputs so they never blow the context window
        String trimmedCv = truncate(cvText, MAX_CV_CHARS);
        String trimmedJd = truncate(jobDescription, MAX_JD_CHARS);

        String prompt = buildPrompt(trimmedCv, trimmedJd, company, position);

        Map<String, Object> requestBody = Map.of(
                "contents", List.of(
                        Map.of("parts", List.of(Map.of("text", prompt)))
                ),
                "generationConfig", Map.of(
                        "temperature", 0.4,
                        "maxOutputTokens", 800   // 800 tokens ≈ 600 words, plenty for a 300-word letter
                )
        );

        try {
            log.info("Generating cover letter for '{}' at '{}'", position, company);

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

            Candidate candidate = response.candidates().get(0);

            // Log finish reason so we can debug truncation
            log.info("Gemini finishReason: {}", candidate.finishReason());

            if ("MAX_TOKENS".equals(candidate.finishReason())) {
                log.warn("Gemini hit token limit — output may be truncated.");
            }

            String text = candidate.content().parts().get(0).text().strip();
            log.info("Cover letter generated ({} chars).", text.length());
            return text;

        } catch (IllegalStateException e) {
            throw e;
        } catch (Exception e) {
            log.error("Gemini API call failed", e);
            throw new IllegalStateException("AI service failed: " + e.getMessage(), e);
        }
    }

    // ── Prompt ───────────────────────────────────────────────────────────────

    private String buildPrompt(String cvText, String jobDescription,
                               String company, String position) {
        return """
                You are a professional cover letter writer.
                Write a COMPLETE cover letter that fits in under 300 words.

                STRICT RULES:
                1. Total length: 250-300 words maximum. Be concise.
                2. NEVER invent skills, experience, or qualifications not in the CV.
                3. Only use skills from the CV that match the job description.
                4. Name specific technologies, tools, and roles from the CV.
                5. No filler phrases. Facts only.
                6. You MUST write every section below before stopping.

                STRUCTURE (follow exactly, do not skip any section):
                Dear Hiring Manager,

                [Paragraph 1 — 2 sentences: state the role, company, and top matching qualification.]

                [Paragraph 2 — 3 sentences: name 3 specific skills/tools from the CV that match the job.]

                [Paragraph 3 — 2 sentences: express interest in the company and invite them to respond.]

                Yours sincerely,
                [Full name from CV]

                Output ONLY the cover letter. No markdown, no extra commentary.

                CV:
                %s

                JOB: %s at %s
                JOB DESCRIPTION:
                %s
                """.formatted(cvText, position, company, jobDescription);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private String truncate(String text, int maxChars) {
        if (text == null) return "";
        return text.length() <= maxChars ? text : text.substring(0, maxChars) + "...";
    }

    // ── Gemini response records ───────────────────────────────────────────────

    record GeminiResponse(List<Candidate> candidates) {}
    record Candidate(Content content, String finishReason) {}
    record Content(List<Part> parts) {}
    record Part(String text) {}
}
