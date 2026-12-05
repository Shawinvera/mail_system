package com.mailflow.api.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "email_messages")
public class EmailMessage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String senderName;

    @Column(nullable = false, length = 255)
    private String senderEmail;

    @Column(nullable = false, length = 300)
    private String subject;

    @Column(nullable = false, length = 500)
    private String excerpt;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String body;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private MailCategory category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private MailPriority priority;

    @Column(nullable = false)
    private boolean unread;

    @Column(nullable = false)
    private boolean starred;

    @Column(nullable = false)
    private Instant receivedAt;

    @Column(nullable = false, length = 1000)
    private String summary;

    @Column(nullable = false, length = 300)
    private String suggestedAction;

    @Column(length = 160)
    private String company;

    @Column(length = 160)
    private String position;

    protected EmailMessage() {
    }

    public EmailMessage(
            String senderName,
            String senderEmail,
            String subject,
            String excerpt,
            String body,
            MailCategory category,
            MailPriority priority,
            boolean unread,
            boolean starred,
            Instant receivedAt,
            String summary,
            String suggestedAction,
            String company,
            String position) {
        this.senderName = senderName;
        this.senderEmail = senderEmail;
        this.subject = subject;
        this.excerpt = excerpt;
        this.body = body;
        this.category = category;
        this.priority = priority;
        this.unread = unread;
        this.starred = starred;
        this.receivedAt = receivedAt;
        this.summary = summary;
        this.suggestedAction = suggestedAction;
        this.company = company;
        this.position = position;
    }

    public Long getId() {
        return id;
    }

    public String getSenderName() {
        return senderName;
    }

    public String getSenderEmail() {
        return senderEmail;
    }

    public String getSubject() {
        return subject;
    }

    public String getExcerpt() {
        return excerpt;
    }

    public String getBody() {
        return body;
    }

    public MailCategory getCategory() {
        return category;
    }

    public MailPriority getPriority() {
        return priority;
    }

    public boolean isUnread() {
        return unread;
    }

    public boolean isStarred() {
        return starred;
    }

    public Instant getReceivedAt() {
        return receivedAt;
    }

    public String getSummary() {
        return summary;
    }

    public String getSuggestedAction() {
        return suggestedAction;
    }

    public String getCompany() {
        return company;
    }

    public String getPosition() {
        return position;
    }

    public void markAsRead() {
        this.unread = false;
    }

    public void setStarred(boolean starred) {
        this.starred = starred;
    }
}
