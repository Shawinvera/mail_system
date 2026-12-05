package com.mailflow.api.dto;

import com.mailflow.api.domain.MailAccount;
import java.time.Instant;

public record MailAccountResponse(
        Long id,
        String emailAddress,
        String imapHost,
        int imapPort,
        Instant connectedAt,
        boolean active
) {
    public static MailAccountResponse from(MailAccount account) {
        return new MailAccountResponse(
                account.getId(),
                account.getEmailAddress(),
                account.getImapHost(),
                account.getImapPort(),
                account.getConnectedAt(),
                account.isActive()
        );
    }
}
