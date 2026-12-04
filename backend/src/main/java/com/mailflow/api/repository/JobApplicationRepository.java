package com.mailflow.api.repository;

import com.mailflow.api.domain.ApplicationStatus;
import com.mailflow.api.domain.JobApplication;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {
    List<JobApplication> findAllByOrderByAppliedAtDesc();

    List<JobApplication> findAllByStatusOrderByAppliedAtDesc(ApplicationStatus status);

    long countByStatusIn(Collection<ApplicationStatus> statuses);

    long countByStatus(ApplicationStatus status);
}
