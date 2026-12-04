package com.mailflow.api.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "job_applications")
public class JobApplication {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 160)
    private String company;

    @Column(nullable = false, length = 160)
    private String position;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private ApplicationStatus status;

    @Column(nullable = false)
    private LocalDate appliedAt;

    private LocalDateTime nextEventAt;
    private LocalDate assessmentDeadline;

    @Column(length = 120)
    private String recruiterName;

    @Column(length = 255)
    private String recruiterEmail;

    @Column(length = 1000)
    private String jobDescriptionUrl;

    protected JobApplication() {
    }

    public JobApplication(
            String company,
            String position,
            ApplicationStatus status,
            LocalDate appliedAt,
            LocalDateTime nextEventAt,
            LocalDate assessmentDeadline,
            String recruiterName,
            String recruiterEmail,
            String jobDescriptionUrl) {
        this.company = company;
        this.position = position;
        this.status = status;
        this.appliedAt = appliedAt;
        this.nextEventAt = nextEventAt;
        this.assessmentDeadline = assessmentDeadline;
        this.recruiterName = recruiterName;
        this.recruiterEmail = recruiterEmail;
        this.jobDescriptionUrl = jobDescriptionUrl;
    }

    public Long getId() {
        return id;
    }

    public String getCompany() {
        return company;
    }

    public String getPosition() {
        return position;
    }

    public ApplicationStatus getStatus() {
        return status;
    }

    public LocalDate getAppliedAt() {
        return appliedAt;
    }

    public LocalDateTime getNextEventAt() {
        return nextEventAt;
    }

    public LocalDate getAssessmentDeadline() {
        return assessmentDeadline;
    }

    public String getRecruiterName() {
        return recruiterName;
    }

    public String getRecruiterEmail() {
        return recruiterEmail;
    }

    public String getJobDescriptionUrl() {
        return jobDescriptionUrl;
    }
}
