package com.mailflow.api.web;

import com.mailflow.api.dto.CoverLetterResponse;
import com.mailflow.api.dto.CvProfileResponse;
import com.mailflow.api.dto.GenerateCoverLetterRequest;
import com.mailflow.api.dto.UpdateCoverLetterRequest;
import com.mailflow.api.service.CareerAssistantService;
import com.mailflow.api.service.CoverLetterExportService;
import jakarta.validation.Valid;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/career-assistant")
public class CareerAssistantController {

    private final CareerAssistantService careerAssistantService;
    private final CoverLetterExportService coverLetterExportService;

    public CareerAssistantController(CareerAssistantService careerAssistantService,
                                     CoverLetterExportService coverLetterExportService) {
        this.careerAssistantService = careerAssistantService;
        this.coverLetterExportService = coverLetterExportService;
    }

    /**
     * Upload CV (PDF or DOCX).
     * Extracts text and stores it.
     */
    @PostMapping(value = "/cv", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public CvProfileResponse uploadCv(
            @RequestHeader("X-Session-Id") String sessionId,
            @RequestParam("file") MultipartFile file) {
        return careerAssistantService.uploadCv(sessionId, file);
    }

    /**
     * Get the uploaded CV profile for the current session.
     */
    @GetMapping("/cv")
    public CvProfileResponse getCvProfile(@RequestHeader("X-Session-Id") String sessionId) {
        return careerAssistantService.getCvProfile(sessionId);
    }

    /**
     * Generate a tailored cover letter based on the uploaded CV and a job description.
     */
    @PostMapping("/cover-letters")
    public CoverLetterResponse generateCoverLetter(
            @RequestHeader("X-Session-Id") String sessionId,
            @Valid @RequestBody GenerateCoverLetterRequest request) {
        return careerAssistantService.generateCoverLetter(sessionId, request);
    }

    /**
     * List all cover letters for the current session.
     */
    @GetMapping("/cover-letters")
    public List<CoverLetterResponse> listCoverLetters(@RequestHeader("X-Session-Id") String sessionId) {
        return careerAssistantService.listCoverLetters(sessionId);
    }

    /**
     * Get a specific cover letter by ID.
     */
    @GetMapping("/cover-letters/{id}")
    public CoverLetterResponse getCoverLetter(
            @RequestHeader("X-Session-Id") String sessionId,
            @PathVariable Long id) {
        return careerAssistantService.getCoverLetter(sessionId, id);
    }

    /**
     * Update a cover letter after user edits.
     */
    @PutMapping("/cover-letters/{id}")
    public CoverLetterResponse updateCoverLetter(
            @RequestHeader("X-Session-Id") String sessionId,
            @PathVariable Long id,
            @Valid @RequestBody UpdateCoverLetterRequest request) {
        return careerAssistantService.updateCoverLetter(sessionId, id, request);
    }

    /**
     * Delete a cover letter.
     */
    @DeleteMapping("/cover-letters/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCoverLetter(
            @RequestHeader("X-Session-Id") String sessionId,
            @PathVariable Long id) {
        careerAssistantService.deleteCoverLetter(sessionId, id);
    }

    /**
     * Download a cover letter as a DOCX file.
     */
    @GetMapping("/cover-letters/{id}/export/docx")
    public ResponseEntity<byte[]> exportAsDocx(
            @RequestHeader("X-Session-Id") String sessionId,
            @PathVariable Long id) {

        byte[] docx = coverLetterExportService.exportAsDocx(sessionId, id);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType(
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document"));
        headers.setContentDisposition(
                ContentDisposition.attachment().filename("cover-letter.docx").build());
        headers.setContentLength(docx.length);

        return ResponseEntity.ok().headers(headers).body(docx);
    }
}
