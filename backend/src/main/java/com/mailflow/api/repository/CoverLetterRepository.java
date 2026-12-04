package com.mailflow.api.repository;

import com.mailflow.api.domain.CoverLetter;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CoverLetterRepository extends JpaRepository<CoverLetter, Long> {
    List<CoverLetter> findBySessionIdOrderByGeneratedAtDesc(String sessionId);
    Optional<CoverLetter> findByIdAndSessionId(Long id, String sessionId);
}
