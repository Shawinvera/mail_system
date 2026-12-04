package com.mailflow.api.service;

import com.mailflow.api.domain.ApplicationStatus;
import com.mailflow.api.dto.JobApplicationResponse;
import com.mailflow.api.repository.JobApplicationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class JobApplicationService {
    private final JobApplicationRepository jobApplicationRepository;

    public JobApplicationService(JobApplicationRepository jobApplicationRepository) {
        this.jobApplicationRepository = jobApplicationRepository;
    }

    public List<JobApplicationResponse> list(ApplicationStatus status) {
        var applications = status == null
                ? jobApplicationRepository.findAllByOrderByAppliedAtDesc()
                : jobApplicationRepository.findAllByStatusOrderByAppliedAtDesc(status);
        return applications.stream()
                .map(JobApplicationResponse::from)
                .toList();
    }
}
