package com.mailflow.api.service;

import com.mailflow.api.domain.MailAccount;
import com.mailflow.api.domain.MailCategory;
import com.mailflow.api.domain.MailPriority;
import com.mailflow.api.dto.EmailResponse;
import com.mailflow.api.domain.EmailMessage;
import com.mailflow.api.repository.EmailMessageRepository;
import com.mailflow.api.repository.MailAccountRepository;
import jakarta.mail.*;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMultipart;
import jakarta.mail.search.FlagTerm;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.time.Instant;
import java.util.*;

/**
 * Connects to a real Gmail (or any IMAP) inbox and syncs emails.
 */
@Service
public class ImapMailService {

    private static final Logger log = LoggerFactory.getLogger(ImapMailService.class);
    private static final int FETCH_LIMIT = 50;

    private final MailAccountRepository mailAccountRepository;
    private final EmailMessageRepository emailMessageRepository;

    public ImapMailService(MailAccountRepository mailAccountRepository,
                           EmailMessageRepository emailMessageRepository) {
        this.mailAccountRepository = mailAccountRepository;
        this.emailMessageRepository = emailMessageRepository;
    }

    /**
     * Test that the IMAP credentials actually work before saving them.
     */
    public void testConnection(String host, int port, String email, String password) {
        try {
            Store store = openStore(host, port, email, password);
            store.close();
        } catch (MessagingException e) {
            throw new IllegalArgumentException(
                    "Could not connect to " + host + ": " + e.getMessage());
        }
    }

    /**
     * Fetch the latest emails from the inbox and save them to the database.
     * Returns the number of new emails synced.
     */
    @Transactional
    public int syncInbox(MailAccount account) {
        int synced = 0;
        Store store = null;
        Folder folder = null;

        try {
            store  = openStore(account.getImapHost(), account.getImapPort(),
                               account.getEmailAddress(), account.getAppPassword());
            folder = store.getFolder("INBOX");
            folder.open(Folder.READ_ONLY);

            int total      = folder.getMessageCount();
            int start      = Math.max(1, total - FETCH_LIMIT + 1);
            Message[] msgs = folder.getMessages(start, total);

            // Fetch in reverse so newest comes first
            for (int i = msgs.length - 1; i >= 0; i--) {
                Message msg = msgs[i];
                try {
                    String subject  = msg.getSubject() != null ? msg.getSubject() : "(no subject)";
                    String from     = parseFrom(msg);
                    String fromEmail = parseFromEmail(msg);
                    String body     = extractBody(msg);
                    String excerpt  = body.length() > 200 ? body.substring(0, 200) + "…" : body;
                    Instant received = msg.getReceivedDate() != null
                            ? msg.getReceivedDate().toInstant()
                            : Instant.now();
                    boolean unread  = !msg.isSet(Flags.Flag.SEEN);

                    // Skip if already saved
                    if (emailMessageRepository.existsBySubjectAndReceivedAt(subject, received)) {
                        continue;
                    }

                    EmailMessage email = new EmailMessage(
                            from, fromEmail, subject, excerpt, body,
                            MailCategory.PRIMARY, MailPriority.MEDIUM,
                            unread, false, received,
                            excerpt, "Review this email", null, null);

                    emailMessageRepository.save(email);
                    synced++;
                } catch (Exception e) {
                    log.warn("Skipping message due to error: {}", e.getMessage());
                }
            }

            log.info("Synced {} new emails from {}", synced, account.getEmailAddress());

        } catch (MessagingException e) {
            throw new IllegalStateException("Failed to sync inbox: " + e.getMessage(), e);
        } finally {
            closeQuietly(folder, store);
        }
        return synced;
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private Store openStore(String host, int port, String email, String password)
            throws MessagingException {
        Properties props = new Properties();
        props.put("mail.store.protocol",        "imaps");
        props.put("mail.imaps.host",            host);
        props.put("mail.imaps.port",            String.valueOf(port));
        props.put("mail.imaps.ssl.enable",      "true");
        props.put("mail.imaps.connectiontimeout", "10000");
        props.put("mail.imaps.timeout",           "10000");

        Session session = Session.getInstance(props);
        Store   store   = session.getStore("imaps");
        store.connect(host, port, email, password);
        return store;
    }

    private String parseFrom(Message msg) {
        try {
            Address[] from = msg.getFrom();
            if (from != null && from.length > 0 && from[0] instanceof InternetAddress ia) {
                String personal = ia.getPersonal();
                return personal != null ? personal : ia.getAddress();
            }
        } catch (MessagingException ignored) {}
        return "Unknown";
    }

    private String parseFromEmail(Message msg) {
        try {
            Address[] from = msg.getFrom();
            if (from != null && from.length > 0 && from[0] instanceof InternetAddress ia) {
                return ia.getAddress();
            }
        } catch (MessagingException ignored) {}
        return "";
    }

    private String extractBody(Message msg) throws MessagingException, IOException {
        Object content = msg.getContent();
        if (content instanceof String text) {
            return text.trim();
        }
        if (content instanceof MimeMultipart multipart) {
            return extractFromMultipart(multipart);
        }
        return "";
    }

    private String extractFromMultipart(MimeMultipart multipart)
            throws MessagingException, IOException {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < multipart.getCount(); i++) {
            BodyPart part = multipart.getBodyPart(i);
            String type = part.getContentType().toLowerCase();
            if (type.startsWith("text/plain")) {
                sb.append(part.getContent());
            } else if (type.startsWith("multipart/")) {
                sb.append(extractFromMultipart((MimeMultipart) part.getContent()));
            }
        }
        // Fall back to HTML parts if no plain text found
        if (sb.isEmpty()) {
            for (int i = 0; i < multipart.getCount(); i++) {
                BodyPart part = multipart.getBodyPart(i);
                if (part.getContentType().toLowerCase().startsWith("text/html")) {
                    String html = part.getContent().toString();
                    sb.append(html.replaceAll("<[^>]+>", " ").replaceAll("\\s+", " ").trim());
                }
            }
        }
        return sb.toString().trim();
    }

    private void closeQuietly(Folder folder, Store store) {
        try { if (folder != null && folder.isOpen()) folder.close(false); } catch (Exception ignored) {}
        try { if (store  != null && store.isConnected()) store.close();   } catch (Exception ignored) {}
    }
}
