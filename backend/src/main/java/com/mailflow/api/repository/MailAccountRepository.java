package com.mailflow.api.repository;

import com.mailflow.api.domain.MailAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MailAccountRepository extends JpaRepository<MailAccount, Long> {
    Optional<MailAccount> findBySessionIdAndEmailAddress(String sessionId, String emailAddress);
    List<MailAccount> findBySessionIdAndActiveTrue(String sessionId);
    Optional<MailAccount> findByIdAndSessionId(Long id, String sessionId);
}
