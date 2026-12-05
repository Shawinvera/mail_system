package com.mailflow.api.service;

import com.mailflow.api.domain.MailAccount;
import com.mailflow.api.dto.ConnectMailAccountRequest;
import com.mailflow.api.dto.MailAccountResponse;
import com.mailflow.api.repository.MailAccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
@Transactional
public class MailAccountService {

    private final MailAccountRepository mailAccountRepository;
    private final ImapMailService imapMailService;

    public MailAccountService(MailAccountRepository mailAccountRepository,
                              ImapMailService imapMailService) {
        this.mailAccountRepository = mailAccountRepository;
        this.imapMailService       = imapMailService;
    }

    /** Test credentials then save the account. */
    public MailAccountResponse connect(String sessionId, ConnectMailAccountRequest req) {
        // Test connection first — throws IllegalArgumentException if it fails
        imapMailService.testConnection(req.imapHost(), req.imapPort(),
                                       req.emailAddress(), req.appPassword());

        MailAccount account = mailAccountRepository
                .findBySessionIdAndEmailAddress(sessionId, req.emailAddress())
                .orElse(null);

        if (account == null) {
            account = new MailAccount(sessionId, req.emailAddress(),
                                      req.imapHost(), req.imapPort(), req.appPassword());
            mailAccountRepository.save(account);
        } else {
            account.update(req.imapHost(), req.imapPort(), req.appPassword());
        }

        // Immediately sync the inbox
        imapMailService.syncInbox(account);

        return MailAccountResponse.from(account);
    }

    /** Sync the inbox for an existing account and return new email count. */
    public int sync(String sessionId, Long id) {
        MailAccount account = mailAccountRepository.findByIdAndSessionId(id, sessionId)
                .orElseThrow(() -> new NoSuchElementException("Account not found."));
        return imapMailService.syncInbox(account);
    }

    /** List all connected accounts for a session. */
    @Transactional(readOnly = true)
    public List<MailAccountResponse> list(String sessionId) {
        return mailAccountRepository.findBySessionIdAndActiveTrue(sessionId)
                .stream().map(MailAccountResponse::from).toList();
    }

    /** Disconnect an account. */
    public void disconnect(String sessionId, Long id) {
        MailAccount account = mailAccountRepository.findByIdAndSessionId(id, sessionId)
                .orElseThrow(() -> new NoSuchElementException("Account not found."));
        account.deactivate();
    }
}
