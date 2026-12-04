package com.mailflow.api.dto;

import com.mailflow.api.domain.EmailMessage;

import java.time.Instant;

public record EmailResponse(
        Long id,
        String sender,
        String senderEmail,
        String subject,
        String excerpt,
        String body,
        String category,
        String priority,
        boolean unread,
        boolean starred,
        Instant receivedAt,
        String summary,
        String suggestedAction,
        String company,
        String position) {

    public static EmailResponse from(EmailMessage email) {
        return new EmailResponse(
                email.getId(),
                email.getSenderName(),
                email.getSenderEmail(),
                email.getSubject(),
                email.getExcerpt(),
                email.getBody(),
                email.getCategory().getLabel(),
                email.getPriority().name(),
                email.isUnread(),
                email.isStarred(),
                email.getReceivedAt(),
                email.getSummary(),
                email.getSuggestedAction(),
                email.getCompany(),
                email.getPosition());
    }
}
