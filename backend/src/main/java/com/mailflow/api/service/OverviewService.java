package com.mailflow.api.service;

import com.mailflow.api.domain.ApplicationStatus;
import com.mailflow.api.domain.MailPriority;
import com.mailflow.api.dto.OverviewResponse;
import com.mailflow.api.repository.EmailMessageRepository;
import com.mailflow.api.repository.JobApplicationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumSet;

@Service
@Transactional(readOnly = true)
public class OverviewService {
    private final EmailMessageRepository emailRepository;
    private final JobApplicationRepository jobApplicationRepository;

    public OverviewService(
            EmailMessageRepository emailRepository,
            JobApplicationRepository jobApplicationRepository) {
        this.emailRepository = emailRepository;
        this.jobApplicationRepository = jobApplicationRepository;
    }

    public OverviewResponse getOverview() {
        return new OverviewResponse(
                emailRepository.count(),
                emailRepository.countByUnreadTrue(),
                emailRepository.countByPriorityIn(EnumSet.of(MailPriority.HIGH, MailPriority.MEDIUM)),
                jobApplicationRepository.countByStatusIn(EnumSet.of(
                        ApplicationStatus.APPLIED,
                        ApplicationStatus.APPLICATION_RECEIVED,
                        ApplicationStatus.UNDER_REVIEW,
                        ApplicationStatus.SHORTLISTED,
                        ApplicationStatus.ASSESSMENT,
                        ApplicationStatus.INTERVIEW_SCHEDULED,
                        ApplicationStatus.INTERVIEW_COMPLETED,
                        ApplicationStatus.OFFER_RECEIVED)),
                jobApplicationRepository.countByStatus(ApplicationStatus.INTERVIEW_SCHEDULED));
    }
}
