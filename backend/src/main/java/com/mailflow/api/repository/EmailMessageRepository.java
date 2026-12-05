package com.mailflow.api.repository;

import com.mailflow.api.domain.EmailMessage;
import com.mailflow.api.domain.MailCategory;
import com.mailflow.api.domain.MailPriority;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface EmailMessageRepository extends JpaRepository<EmailMessage, Long> {
    @Query("""
            select email from EmailMessage email
            where (:category is null or email.category = :category)
              and (:unread is null or email.unread = :unread)
              and (:starred is null or email.starred = :starred)
              and (:search is null
                   or lower(email.senderName) like lower(concat('%', :search, '%'))
                   or lower(email.senderEmail) like lower(concat('%', :search, '%'))
                   or lower(email.subject) like lower(concat('%', :search, '%'))
                   or lower(email.summary) like lower(concat('%', :search, '%'))
                   or lower(email.company) like lower(concat('%', :search, '%')))
            order by email.receivedAt desc
            """)
    List<EmailMessage> searchInbox(
            @Param("category") MailCategory category,
            @Param("unread") Boolean unread,
            @Param("starred") Boolean starred,
            @Param("search") String search);

    long countByUnreadTrue();

    long countByPriorityIn(Collection<MailPriority> priorities);

    long countByCategory(MailCategory category);

    long countByCategoryAndUnreadTrue(MailCategory category);

    boolean existsBySubjectAndReceivedAt(String subject, java.time.Instant receivedAt);
}
