package com.mailflow.api.web;

import com.mailflow.api.domain.ApplicationStatus;
import com.mailflow.api.dto.JobApplicationResponse;
import com.mailflow.api.service.JobApplicationService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/job-applications")
public class JobApplicationController {
    private final JobApplicationService jobApplicationService;

    public JobApplicationController(JobApplicationService jobApplicationService) {
        this.jobApplicationService = jobApplicationService;
    }

    @GetMapping
    public List<JobApplicationResponse> list(
            @RequestParam(required = false) ApplicationStatus status) {
        return jobApplicationService.list(status);
    }
}
