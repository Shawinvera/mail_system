package com.mailflow.api.dto;

import com.mailflow.api.domain.JobApplication;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record JobApplicationResponse(
        Long id,
        String company,
        String position,
        String status,
        LocalDate appliedAt,
        LocalDateTime nextEventAt,
        LocalDate assessmentDeadline,
        String recruiterName,
        String recruiterEmail,
        String jobDescriptionUrl) {

    public static JobApplicationResponse from(JobApplication application) {
        return new JobApplicationResponse(
                application.getId(),
                application.getCompany(),
                application.getPosition(),
                application.getStatus().name(),
                application.getAppliedAt(),
                application.getNextEventAt(),
                application.getAssessmentDeadline(),
                application.getRecruiterName(),
                application.getRecruiterEmail(),
                application.getJobDescriptionUrl());
    }
}
