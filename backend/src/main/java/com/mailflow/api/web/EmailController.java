package com.mailflow.api.web;

import com.mailflow.api.domain.MailCategory;
import com.mailflow.api.dto.CategoryResponse;
import com.mailflow.api.dto.EmailResponse;
import com.mailflow.api.dto.StarRequest;
import com.mailflow.api.service.EmailService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class EmailController {
    private final EmailService emailService;

    public EmailController(EmailService emailService) {
        this.emailService = emailService;
    }

    @GetMapping("/emails")
    public List<EmailResponse> searchEmails(
            @RequestParam(required = false) MailCategory category,
            @RequestParam(required = false) Boolean unread,
            @RequestParam(required = false) Boolean starred,
            @RequestParam(required = false) String search) {
        return emailService.search(category, unread, starred, search);
    }

    @GetMapping("/emails/{id}")
    public EmailResponse getEmail(@PathVariable long id) {
        return emailService.getById(id);
    }

    @PatchMapping("/emails/{id}/read")
    public EmailResponse markAsRead(@PathVariable long id) {
        return emailService.markAsRead(id);
    }

    @PatchMapping("/emails/{id}/star")
    public EmailResponse updateStarred(
            @PathVariable long id,
            @Valid @RequestBody StarRequest request) {
        return emailService.updateStarred(id, request.starred());
    }

    @GetMapping("/categories")
    public List<CategoryResponse> getCategories() {
        return emailService.getCategories();
    }
}
