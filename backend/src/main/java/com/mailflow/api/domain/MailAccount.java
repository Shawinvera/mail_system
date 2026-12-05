package com.mailflow.api.domain;

import jakarta.persistence.*;
import java.time.Instant;

/**
 * Stores an IMAP email account connection for a user session.
 */
@Entity
@Table(name = "mail_accounts")
public class MailAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 128)
    private String sessionId;

    @Column(nullable = false, length = 255)
    private String emailAddress;

    @Column(nullable = false, length = 255)
    private String imapHost;

    @Column(nullable = false)
    private int imapPort;

    /** Stored app password — in production this should be encrypted */
    @Column(nullable = false, length = 255)
    private String appPassword;

    @Column(nullable = false)
    private Instant connectedAt;

    @Column(nullable = false)
    private boolean active;

    protected MailAccount() {}

    public MailAccount(String sessionId, String emailAddress, String imapHost,
                       int imapPort, String appPassword) {
        this.sessionId   = sessionId;
        this.emailAddress = emailAddress;
        this.imapHost    = imapHost;
        this.imapPort    = imapPort;
        this.appPassword = appPassword;
        this.connectedAt = Instant.now();
        this.active      = true;
    }

    public Long getId()             { return id; }
    public String getSessionId()    { return sessionId; }
    public String getEmailAddress() { return emailAddress; }
    public String getImapHost()     { return imapHost; }
    public int getImapPort()        { return imapPort; }
    public String getAppPassword()  { return appPassword; }
    public Instant getConnectedAt() { return connectedAt; }
    public boolean isActive()       { return active; }

    public void update(String imapHost, int imapPort, String appPassword) {
        this.imapHost    = imapHost;
        this.imapPort    = imapPort;
        this.appPassword = appPassword;
        this.connectedAt = Instant.now();
        this.active      = true;
    }

    public void deactivate() { this.active = false; }
}
