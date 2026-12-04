package com.mailflow.api.service;

import com.theokanning.openai.completion.chat.ChatCompletionRequest;
import com.theokanning.openai.completion.chat.ChatMessage;
import com.theokanning.openai.completion.chat.ChatMessageRole;
import com.theokanning.openai.service.OpenAiService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;

/**
 * Uses OpenAI to generate a tailored cover letter based on the user's CV and a job description.
 */
@Service
public class AiCoverLetterService {

    private static final Logger log = LoggerFactory.getLogger(AiCoverLetterService.class);

    private final OpenAiService openAiService;
    private final String model;

    public AiCoverLetterService(
            @Value("${openai.api-key}") String apiKey,
            @Value("${openai.model:gpt-4o-mini}") String model) {
        this.model = model;
        if (apiKey == null || apiKey.isBlank() || apiKey.equals("your-openai-key-here")) {
            log.warn("OpenAI API key is not configured. Cover letter generation will not work.");
            this.openAiService = null;
        } else {
            this.openAiService = new OpenAiService(apiKey, Duration.ofSeconds(60));
        }
    }

    /**
     * Generate a professional cover letter that matches the CV against the job description.
     * Never invents qualifications.
     */
    public String generateCoverLetter(String cvText, String jobDescription, String company, String position) {
        if (openAiService == null) {
            throw new IllegalStateException(
                    "OpenAI API is not configured. Please set openai.api-key in application.yml.");
        }

        String systemPrompt = """
            You are an expert career coach and professional cover letter writer.
            Your task is to create a tailored, professional cover letter based strictly on the candidate's actual CV.
            
            RULES:
            1. NEVER invent qualifications, experience, certifications, projects, or skills not present in the CV.
            2. Match relevant experience and skills from the CV to the job description.
            3. Highlight achievements and technical skills that align with the job requirements.
            4. Use a professional, confident, and engaging tone.
            5. Keep the letter between 300-400 words.
            6. Structure: opening paragraph (introduction), 2-3 body paragraphs (relevant experience and skills), closing paragraph (call to action).
            7. Do not include the applicant's address, date, or company address at the top. Start directly with the salutation.
            8. Use "Dear Hiring Manager," if no specific contact is mentioned in the job description.
            
            Your response must ONLY contain the cover letter text, no preamble or explanation.
            """;

        String userPrompt = String.format("""
            Here is the candidate's CV:
            
            ---
            %s
            ---
            
            Here is the job description for %s at %s:
            
            ---
            %s
            ---
            
            Generate a professional cover letter for this job application.
            """, cvText, position, company, jobDescription);

        try {
            ChatCompletionRequest request = ChatCompletionRequest.builder()
                    .model(model)
                    .messages(List.of(
                            new ChatMessage(ChatMessageRole.SYSTEM.value(), systemPrompt),
                            new ChatMessage(ChatMessageRole.USER.value(), userPrompt)
                    ))
                    .temperature(0.7)
                    .maxTokens(1000)
                    .build();

            String response = openAiService.createChatCompletion(request)
                    .getChoices()
                    .get(0)
                    .getMessage()
                    .getContent()
                    .strip();

            log.info("Generated cover letter for position: {} at {}", position, company);
            return response;

        } catch (Exception e) {
            log.error("Failed to generate cover letter using OpenAI", e);
            throw new IllegalStateException("AI service failed: " + e.getMessage(), e);
        }
    }
}
