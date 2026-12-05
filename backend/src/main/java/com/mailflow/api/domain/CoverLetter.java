package com.mailflow.api.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

/**
 * A generated cover letter for a specific job application.
 * Stored so user can retrieve and edit it later.
 */
@Entity
@Table(name = "cover_letters")
public class CoverLetter {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 128)
    private String sessionId;

    @Column(nullable = false, length = 160)
    private String company;

    @Column(nullable = false, length = 160)
    private String position;

    /** The job description text the user provided. */
    @Column(nullable = false, columnDefinition = "TEXT")
    private String jobDescription;

    /** The AI-generated cover letter content. */
    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(nullable = false)
    private Instant generatedAt;

    protected CoverLetter() {}

    public CoverLetter(String sessionId, String company, String position, String jobDescription, String content, Instant generatedAt) {
        this.sessionId = sessionId;
        this.company = company;
        this.position = position;
        this.jobDescription = jobDescription;
        this.content = content;
        this.generatedAt = generatedAt;
    }

    public Long getId() { return id; }
    public String getSessionId() { return sessionId; }
    public String getCompany() { return company; }
    public String getPosition() { return position; }
    public String getJobDescription() { return jobDescription; }
    public String getContent() { return content; }
    public Instant getGeneratedAt() { return generatedAt; }

    public void updateContent(String content) {
        this.content = content;
    }
}
