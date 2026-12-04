package com.mailflow.api.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

/**
 * Stores a user's extracted CV text and metadata.
 * One profile per user session (keyed by sessionId for now;
 * replace with real user auth when you add accounts).
 */
@Entity
@Table(name = "cv_profiles")
public class CvProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Client-generated session or user identifier. */
    @Column(nullable = false, length = 128)
    private String sessionId;

    /** Original filename as uploaded. */
    @Column(nullable = false, length = 255)
    private String fileName;

    /** Full plain-text extracted from the CV file. */
    @Column(nullable = false, columnDefinition = "text")
    private String extractedText;

    @Column(nullable = false)
    private Instant uploadedAt;

    protected CvProfile() {}

    public CvProfile(String sessionId, String fileName, String extractedText, Instant uploadedAt) {
        this.sessionId = sessionId;
        this.fileName = fileName;
        this.extractedText = extractedText;
        this.uploadedAt = uploadedAt;
    }

    public Long getId() { return id; }
    public String getSessionId() { return sessionId; }
    public String getFileName() { return fileName; }
    public String getExtractedText() { return extractedText; }
    public Instant getUploadedAt() { return uploadedAt; }

    public void update(String fileName, String extractedText) {
        this.fileName = fileName;
        this.extractedText = extractedText;
        this.uploadedAt = Instant.now();
    }
}
