package com.mailflow.api.dto;

public record OverviewResponse(
        long totalEmails,
        long unreadEmails,
        long actionRequiredEmails,
        long activeJobApplications,
        long upcomingInterviews) {
}
