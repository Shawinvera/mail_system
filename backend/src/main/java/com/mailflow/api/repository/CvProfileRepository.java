package com.mailflow.api.repository;

import com.mailflow.api.domain.CvProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CvProfileRepository extends JpaRepository<CvProfile, Long> {
    Optional<CvProfile> findBySessionId(String sessionId);
}
