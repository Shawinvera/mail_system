package com.mailflow.api.config;

import com.mailflow.api.domain.ApplicationStatus;
import com.mailflow.api.domain.EmailMessage;
import com.mailflow.api.domain.JobApplication;
import com.mailflow.api.domain.MailCategory;
import com.mailflow.api.domain.MailPriority;
import com.mailflow.api.repository.EmailMessageRepository;
import com.mailflow.api.repository.JobApplicationRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Component
@ConditionalOnProperty(name = "app.demo-data.enabled", havingValue = "true", matchIfMissing = true)
public class DemoDataSeeder implements CommandLineRunner {
    private final EmailMessageRepository emailRepository;
    private final JobApplicationRepository jobApplicationRepository;

    public DemoDataSeeder(
            EmailMessageRepository emailRepository,
            JobApplicationRepository jobApplicationRepository) {
        this.emailRepository = emailRepository;
        this.jobApplicationRepository = jobApplicationRepository;
    }

    @Override
    public void run(String... args) {
        seedEmails();
        seedJobApplications();
    }

    private void seedEmails() {
        if (emailRepository.count() > 0) return;

        emailRepository.saveAll(List.of(
                email("Maya Chen", "maya.chen@northstarlabs.com", "We'd love to meet you, Jordan!",
                        "Thanks for sharing your portfolio. Are you free to chat next Tuesday?",
                        "Hi Jordan,\n\nWe'd love to chat about the Product Designer role. Are you free next Tuesday at 10:30 AM?\n\nLooking forward to speaking with you,\nMaya",
                        MailCategory.JOB_APPLICATIONS, MailPriority.HIGH, true, true, 20,
                        "Northstar Labs invited you to a first-round interview for Product Designer.",
                        "Confirm your availability", "Northstar Labs", "Product Designer"),
                email("Brightside Talent", "recruiting@brightside.design", "Your design challenge is ready",
                        "Complete the short take-home exercise by Friday.",
                        "Hello Jordan,\n\nWe're excited to invite you to the next step: a short take-home design exercise. Please submit it by Friday.\n\nBest,\nThe Brightside Team",
                        MailCategory.JOB_APPLICATIONS, MailPriority.MEDIUM, true, false, 40,
                        "Brightside sent a take-home assessment due Friday.",
                        "Complete assessment by Friday", "Brightside", "Senior UX Designer"),
                email("LinkedIn", "notifications@linkedin.com", "Your profile stood out to a recruiter",
                        "A recruiter at Figma viewed your profile.",
                        "Hi Jordan,\n\nA recruiter at Figma viewed your profile today. Explore who's viewing your experience.\n\nThe LinkedIn team",
                        MailCategory.SOCIAL, MailPriority.LOW, true, false, 55,
                        "A recruiter at Figma viewed your LinkedIn profile.",
                        "Review recruiter activity", null, null),
                email("Alex Morgan", "alex.morgan@email.com", "Sunday dinner at ours?",
                        "It's been too long. A few people are coming over this Sunday.",
                        "Hey Jordan!\n\nWe're having a few people over for dinner this Sunday around 6:30. We'd love for you to come by.\n\nAlex",
                        MailCategory.PRIMARY, MailPriority.MEDIUM, false, false, 70,
                        "Alex invited you to dinner this Sunday at 6:30 PM.",
                        "Reply to Alex", null, null),
                email("Stripe", "receipts@stripe.com", "Your receipt from Fable Coffee",
                        "Your payment of $18.50 was successful.",
                        "Thanks for your purchase at Fable Coffee.\n\nTotal: $18.50\nDate: Today\nPayment method: Visa ending in 4242",
                        MailCategory.TRANSACTIONS, MailPriority.LOW, false, false, 100,
                        "Your $18.50 payment at Fable Coffee was successful.",
                        "View receipt", null, null),
                email("Notion", "team@makenotion.com", "Your November workspace recap",
                        "A look back at what your team made happen this month.",
                        "Hi Jordan,\n\nYour team created 18 pages, added 42 comments, and reached 6 project milestones this month.\n\nThe Notion team",
                        MailCategory.UPDATES, MailPriority.LOW, false, false, 900,
                        "Your team created 18 pages and reached 6 project milestones in November.",
                        "View your recap", null, null),
                email("LinkedIn", "jobs-noreply@linkedin.com", "Your application was sent to Figma",
                        "Your Product Designer application was sent.",
                        "Hi Jordan,\n\nYour application for Product Designer at Figma was sent successfully.\n\nThe LinkedIn team",
                        MailCategory.JOB_APPLICATIONS, MailPriority.MEDIUM, false, false, 1100,
                        "LinkedIn confirmed your application for the Product Designer role at Figma.",
                        "Check back for a response", "Figma", "Product Designer"),
                email("Field & Form", "hello@fieldandform.shop", "A little something for your weekend",
                        "Take 20% off the pieces you saved. This weekend only.",
                        "Take 20% off the pieces you saved with code WEEKEND20. Offer ends Sunday at midnight.\n\nField & Form",
                        MailCategory.PROMOTIONS, MailPriority.LOW, false, false, 1300,
                        "Field & Form is offering 20% off saved items through the weekend.",
                        "No action needed", null, null),
                email("Google Security", "no-reply@accounts.google.com", "New sign-in on your Google Account",
                        "We noticed a sign-in from a new device. Review your account activity.",
                        "Hi Jordan,\n\nWe noticed a sign-in to your Google Account from a new device. If you don't recognize this activity, review your account security settings.\n\nThe Google Accounts team",
                        MailCategory.UPDATES, MailPriority.HIGH, true, false, 15,
                        "Google detected a sign-in from a new device and recommends reviewing your account activity.",
                        "Review sign-in activity", null, null)
        ));
    }

    private void seedJobApplications() {
        if (jobApplicationRepository.count() > 0) return;

        LocalDate today = LocalDate.now();
        jobApplicationRepository.saveAll(List.of(
                new JobApplication(
                        "Northstar Labs",
                        "Product Designer",
                        ApplicationStatus.INTERVIEW_SCHEDULED,
                        today.minusDays(5),
                        LocalDateTime.now().plusDays(5).withHour(10).withMinute(30).withSecond(0).withNano(0),
                        null,
                        "Maya Chen",
                        "maya.chen@northstarlabs.com",
                        "https://example.com/jobs/product-designer"),
                new JobApplication(
                        "Brightside",
                        "Senior UX Designer",
                        ApplicationStatus.ASSESSMENT,
                        today.minusDays(3),
                        null,
                        today.plusDays(1),
                        "Brightside Talent",
                        "recruiting@brightside.design",
                        "https://example.com/jobs/senior-ux-designer"),
                new JobApplication(
                        "Figma",
                        "Product Designer",
                        ApplicationStatus.APPLICATION_RECEIVED,
                        today.minusDays(1),
                        null,
                        null,
                        null,
                        null,
                        "https://example.com/jobs/figma-product-designer")
        ));
    }

    private EmailMessage email(
            String sender,
            String senderEmail,
            String subject,
            String excerpt,
            String body,
            MailCategory category,
            MailPriority priority,
            boolean unread,
            boolean starred,
            long minutesAgo,
            String summary,
            String action,
            String company,
            String position) {
        return new EmailMessage(
                sender,
                senderEmail,
                subject,
                excerpt,
                body,
                category,
                priority,
                unread,
                starred,
                Instant.now().minus(Duration.ofMinutes(minutesAgo)),
                summary,
                action,
                company,
                position);
    }
}
