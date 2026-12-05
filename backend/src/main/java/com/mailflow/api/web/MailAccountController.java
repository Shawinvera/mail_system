package com.mailflow.api.web;

import com.mailflow.api.dto.ConnectMailAccountRequest;
import com.mailflow.api.dto.MailAccountResponse;
import com.mailflow.api.service.MailAccountService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/mail-accounts")
public class MailAccountController {

    private final MailAccountService mailAccountService;

    public MailAccountController(MailAccountService mailAccountService) {
        this.mailAccountService = mailAccountService;
    }

    /** Connect a new IMAP account. Tests the connection before saving. */
    @PostMapping
    public MailAccountResponse connect(
            @RequestHeader("X-Session-Id") String sessionId,
            @Valid @RequestBody ConnectMailAccountRequest request) {
        return mailAccountService.connect(sessionId, request);
    }

    /** List all connected accounts. */
    @GetMapping
    public List<MailAccountResponse> list(@RequestHeader("X-Session-Id") String sessionId) {
        return mailAccountService.list(sessionId);
    }

    /** Sync inbox for an account. */
    @PostMapping("/{id}/sync")
    public Map<String, Integer> sync(
            @RequestHeader("X-Session-Id") String sessionId,
            @PathVariable Long id) {
        int count = mailAccountService.sync(sessionId, id);
        return Map.of("newEmails", count);
    }

    /** Disconnect an account. */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void disconnect(
            @RequestHeader("X-Session-Id") String sessionId,
            @PathVariable Long id) {
        mailAccountService.disconnect(sessionId, id);
    }
}
