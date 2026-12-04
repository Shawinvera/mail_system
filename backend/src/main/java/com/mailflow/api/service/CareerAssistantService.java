package com.mailflow.api.service;

import com.mailflow.api.domain.CoverLetter;
import com.mailflow.api.domain.CvProfile;
import com.mailflow.api.dto.CoverLetterResponse;
import com.mailflow.api.dto.CvProfileResponse;
import com.mailflow.api.dto.GenerateCoverLetterRequest;
import com.mailflow.api.dto.UpdateCoverLetterRequest;
import com.mailflow.api.repository.CoverLetterRepository;
import com.mailflow.api.repository.CvProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;

@Service
@Transactional
public class CareerAssistantService {

    private final CvProfileRepository cvProfileRepository;
    private final CoverLetterRepository coverLetterRepository;
    private final CvTextExtractor cvTextExtractor;
    private final AiCoverLetterService aiCoverLetterService;

    public CareerAssistantService(
            CvProfileRepository cvProfileRepository,
            CoverLetterRepository coverLetterRepository,
            CvTextExtractor cvTextExtractor,
            AiCoverLetterService aiCoverLetterService) {
        this.cvProfileRepository = cvProfileRepository;
        this.coverLetterRepository = coverLetterRepository;
        this.cvTextExtractor = cvTextExtractor;
        this.aiCoverLetterService = aiCoverLetterService;
    }

    /**
     * Uploads and replaces the CV for a session.
     * Extracts text, persists it, returns the profile summary.
     */
    public CvProfileResponse uploadCv(String sessionId, MultipartFile file) {
        String extractedText = cvTextExtractor.extract(file);
        String originalFilename = file.getOriginalFilename() != null
                ? file.getOriginalFilename()
                : "cv";

        CvProfile profile = cvProfileRepository.findBySessionId(sessionId)
                .orElse(null);

        if (profile == null) {
            profile = new CvProfile(sessionId, originalFilename, extractedText, Instant.now());
            cvProfileRepository.save(profile);
        } else {
            profile.update(originalFilename, extractedText);
        }

        return CvProfileResponse.from(profile);
    }

    /**
     * Returns the CV profile for the given session, if one exists.
     */
    @Transactional(readOnly = true)
    public CvProfileResponse getCvProfile(String sessionId) {
        return cvProfileRepository.findBySessionId(sessionId)
                .map(CvProfileResponse::from)
                .orElse(null);
    }

    /**
     * Generates a new cover letter using the uploaded CV and provided job description.
     */
    public CoverLetterResponse generateCoverLetter(String sessionId, GenerateCoverLetterRequest request) {
        CvProfile profile = cvProfileRepository.findBySessionId(sessionId)
                .orElseThrow(() -> new NoSuchElementException(
                        "No CV found for this session. Please upload your CV first."));

        String content = aiCoverLetterService.generateCoverLetter(
                profile.getExtractedText(),
                request.jobDescription(),
                request.company(),
                request.position()
        );

        CoverLetter letter = new CoverLetter(
                sessionId,
                request.company(),
                request.position(),
                request.jobDescription(),
                content,
                Instant.now()
        );

        coverLetterRepository.save(letter);
        return CoverLetterResponse.from(letter);
    }

    /**
     * Returns all cover letters for a session in reverse chronological order.
     */
    @Transactional(readOnly = true)
    public List<CoverLetterResponse> listCoverLetters(String sessionId) {
        return coverLetterRepository.findBySessionIdOrderByGeneratedAtDesc(sessionId)
                .stream()
                .map(CoverLetterResponse::from)
                .toList();
    }

    /**
     * Returns a specific cover letter if it belongs to the session.
     */
    @Transactional(readOnly = true)
    public CoverLetterResponse getCoverLetter(String sessionId, Long id) {
        return coverLetterRepository.findByIdAndSessionId(id, sessionId)
                .map(CoverLetterResponse::from)
                .orElseThrow(() -> new NoSuchElementException("Cover letter not found."));
    }

    /**
     * Saves the user's edited version of a cover letter.
     */
    public CoverLetterResponse updateCoverLetter(String sessionId, Long id, UpdateCoverLetterRequest request) {
        CoverLetter letter = coverLetterRepository.findByIdAndSessionId(id, sessionId)
                .orElseThrow(() -> new NoSuchElementException("Cover letter not found."));

        letter.updateContent(request.content());
        return CoverLetterResponse.from(letter);
    }

    /**
     * Deletes a cover letter.
     */
    public void deleteCoverLetter(String sessionId, Long id) {
        CoverLetter letter = coverLetterRepository.findByIdAndSessionId(id, sessionId)
                .orElseThrow(() -> new NoSuchElementException("Cover letter not found."));
        coverLetterRepository.delete(letter);
    }
}
