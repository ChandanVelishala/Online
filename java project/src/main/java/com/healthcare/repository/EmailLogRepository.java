package com.healthcare.repository;

import com.healthcare.model.EmailLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface EmailLogRepository extends JpaRepository<EmailLog, Long> {

    List<EmailLog> findByRecipientEmailAndSentAtBetween(String recipientEmail, LocalDateTime start, LocalDateTime end);
}
