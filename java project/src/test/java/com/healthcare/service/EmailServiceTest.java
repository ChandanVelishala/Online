package com.healthcare.service;

import com.healthcare.model.EmailLog;
import com.healthcare.model.OnboardingToken;
import com.healthcare.model.PasswordResetToken;
import com.healthcare.model.User;
import com.healthcare.repository.EmailLogRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class EmailServiceTest {

    @Mock
    private JavaMailSender mailSender;

    @Mock
    private TemplateEngine templateEngine;

    @Mock
    private EmailLogRepository emailLogRepository;

    @InjectMocks
    private EmailService emailService;

    @Test
    void sendOnboardingEmail_success() throws MessagingException {
        User user = new User();
        user.setEmail("doc@example.com");
        user.setUsername("doctor1");

        OnboardingToken token = new OnboardingToken();
        token.setToken("tok123");

        when(templateEngine.process(eq("email/onboarding"), any(Context.class)))
                .thenReturn("<html>ok</html>");

        MimeMessage mimeMessage = mock(MimeMessage.class);
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);

        doNothing().when(mailSender).send(any(MimeMessage.class));
        when(emailLogRepository.findByRecipientEmailAndSentAtBetween(anyString(), any(), any()))
                .thenReturn(List.of());

        emailService.sendOnboardingEmail(user, "DOC-1234", token, "TempPass!234");

        verify(mailSender, times(1)).send(any(MimeMessage.class));
        verify(emailLogRepository, times(1)).save(any(EmailLog.class));
    }

    @Test
    void rateLimit_blocks_after_5() {
        when(emailLogRepository.findByRecipientEmailAndSentAtBetween(anyString(), any(), any()))
                .thenReturn(List.of(
                        log("SENT"), log("SENT"), log("SENT"), log("SENT"), log("SENT")
                ));
        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                emailService.sendTemplatedEmail("a@b.com", "Subject", "email/onboarding", new HashMap<>(), "ONBOARDING"));
        assertTrue(ex.getMessage().contains("Rate limit"));
        verify(emailLogRepository, never()).save(any(EmailLog.class));
    }

    private EmailLog log(String status) {
        EmailLog l = new EmailLog();
        l.setStatus(status);
        return l;
    }
}
