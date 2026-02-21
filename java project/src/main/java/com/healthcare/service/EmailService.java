package com.healthcare.service;

import com.healthcare.model.EmailLog;
import com.healthcare.model.OnboardingToken;
import com.healthcare.model.PasswordResetToken;
import com.healthcare.model.User;
import com.healthcare.repository.EmailLogRepository;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private TemplateEngine templateEngine;

    @Autowired
    private EmailLogRepository emailLogRepository;

    @Value("${spring.mail.from:}")
    private String fromAddress;

    public void sendOnboardingEmail(User user, String doctorCode, OnboardingToken token, String tempPassword) {
        Map<String, Object> variables = new HashMap<>();
        variables.put("name", user.getUsername());
        variables.put("doctorCode", doctorCode);
        variables.put("tempPassword", tempPassword);
        variables.put("loginLink", buildOnboardingLink(token.getToken()));
        variables.put("expiresHours", 24);
        variables.put("supportEmail", fromAddress);

        String subject = "Welcome to Healthcare System - Doctor Onboarding";
        sendTemplatedEmail(user.getEmail(), subject, "email/onboarding", variables, "ONBOARDING");
    }

    public void sendPasswordResetEmail(User user, PasswordResetToken token) {
        Map<String, Object> variables = new HashMap<>();
        variables.put("name", user.getUsername());
        variables.put("resetLink", buildPasswordResetLink(token.getToken()));
        variables.put("expiresMinutes", 60);
        variables.put("supportEmail", fromAddress);

        String subject = "Password Reset Instructions";
        sendTemplatedEmail(user.getEmail(), subject, "email/reset-password", variables, "PASSWORD_RESET");
    }

    private String buildOnboardingLink(String token) {
        return "/onboarding?token=" + token;
    }

    private String buildPasswordResetLink(String token) {
        return "/reset-password?token=" + token;
    }

    public void sendTemplatedEmail(String to, String subject, String template, Map<String, Object> variables, String emailType) {
        enforceRateLimit(to);

        int maxAttempts = 3;
        int attempt = 0;
        MessagingException lastException = null;

        while (attempt < maxAttempts) {
            attempt++;
            try {
                String html = renderTemplate(template, variables);
                sendHtmlEmail(to, subject, html);
                recordLog(to, subject, template, emailType, "SENT", null, attempt);
                log.info("Email sent to {} subject={} attempt={}", to, subject, attempt);
                return;
            } catch (MessagingException e) {
                lastException = e;
                log.warn("Email send failed to {} subject={} attempt={} error={}", to, subject, attempt, e.getMessage());
                if (attempt < maxAttempts) {
                    try {
                        Thread.sleep(500L * attempt);
                    } catch (InterruptedException ignored) {}
                }
            }
        }

        recordLog(to, subject, template, emailType, "FAILED", lastException != null ? lastException.getMessage() : "Unknown error", maxAttempts);
        throw new RuntimeException("Failed to send email after retries");
    }

    private void enforceRateLimit(String recipient) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime hourAgo = now.minus(1, ChronoUnit.HOURS);
        List<EmailLog> logs = emailLogRepository.findByRecipientEmailAndSentAtBetween(recipient, hourAgo, now);
        long count = logs.stream().filter(l -> "SENT".equals(l.getStatus())).count();
        if (count >= 5) {
            throw new RuntimeException("Rate limit exceeded for recipient " + recipient);
        }
    }

    private String renderTemplate(String templateName, Map<String, Object> variables) {
        Context ctx = new Context();
        variables.forEach(ctx::setVariable);
        return templateEngine.process(templateName, ctx);
    }

    private void sendHtmlEmail(String to, String subject, String html) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED, StandardCharsets.UTF_8.name());
        helper.setTo(to);
        helper.setSubject(subject);
        if (fromAddress != null && !fromAddress.isEmpty()) {
            helper.setFrom(fromAddress);
        }
        helper.setText(html, true);
        mailSender.send(message);
    }

    private void recordLog(String to, String subject, String template, String type, String status, String error, int attempts) {
        EmailLog logEntry = new EmailLog();
        logEntry.setRecipientEmail(to);
        logEntry.setSubject(subject);
        logEntry.setTemplateName(template);
        logEntry.setEmailType(type);
        logEntry.setStatus(status);
        logEntry.setErrorMessage(error);
        logEntry.setAttemptCount(attempts);
        emailLogRepository.save(logEntry);
    }
}
