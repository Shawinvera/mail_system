package com.mailflow.api.service;

import com.mailflow.api.domain.EmailMessage;
import com.mailflow.api.domain.MailCategory;
import com.mailflow.api.domain.MailPriority;
import com.mailflow.api.dto.CategoryResponse;
import com.mailflow.api.dto.EmailResponse;
import com.mailflow.api.repository.EmailMessageRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class EmailService {
    private final EmailMessageRepository emailRepository;

    public EmailService(EmailMessageRepository emailRepository) {
        this.emailRepository = emailRepository;
    }

    public List<EmailResponse> search(
            MailCategory category,
            Boolean unread,
            Boolean starred,
            String search) {
        String normalizedSearch = search == null || search.isBlank() ? null : search.trim();
        return emailRepository.searchInbox(category, unread, starred, normalizedSearch)
                .stream()
                .map(EmailResponse::from)
                .toList();
    }

    public EmailResponse getById(long id) {
        return EmailResponse.from(findEmail(id));
    }

    public List<CategoryResponse> getCategories() {
        return Arrays.stream(MailCategory.values())
                .map(category -> new CategoryResponse(
                        category.getLabel(),
                        emailRepository.countByCategory(category),
                        emailRepository.countByCategoryAndUnreadTrue(category)))
                .toList();
    }

    @Transactional
    public EmailResponse markAsRead(long id) {
        EmailMessage email = findEmail(id);
        email.markAsRead();
        return EmailResponse.from(email);
    }

    @Transactional
    public EmailResponse updateStarred(long id, boolean starred) {
        EmailMessage email = findEmail(id);
        email.setStarred(starred);
        return EmailResponse.from(email);
    }

    private EmailMessage findEmail(long id) {
        return emailRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Email " + id + " was not found."));
    }
}
