package com.healthcare.service;

import com.healthcare.model.PasswordResetAttempt;
import com.healthcare.model.PasswordResetToken;
import com.healthcare.model.User;
import com.healthcare.repository.PasswordResetAttemptRepository;
import com.healthcare.repository.PasswordResetTokenRepository;
import com.healthcare.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
public class PasswordService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordResetTokenRepository passwordResetTokenRepository;

    @Autowired
    private PasswordResetAttemptRepository passwordResetAttemptRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private EmailService emailService;

    @Transactional
    public void initiateReset(String email) {
        boolean exists = userRepository.existsByEmail(email);
        PasswordResetAttempt attempt = new PasswordResetAttempt();
        attempt.setEmail(email);
        attempt.setExists(exists);
        passwordResetAttemptRepository.save(attempt);

        if (!exists) {
            return;
        }

        User user = userRepository.findAll().stream()
                .filter(u -> email.equals(u.getEmail()))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("User not found"));

        PasswordResetToken token = new PasswordResetToken();
        token.setToken(UUID.randomUUID().toString().replace("-", ""));
        token.setUser(user);
        token.setExpiresAt(LocalDateTime.now().plusHours(1));
        token.setUsed(false);
        token = passwordResetTokenRepository.save(token);

        emailService.sendPasswordResetEmail(user, token);
    }

    @Transactional
    public void resetPassword(String tokenValue, String newPassword) {
        Optional<PasswordResetToken> opt = passwordResetTokenRepository.findByToken(tokenValue);
        PasswordResetToken token = opt.orElseThrow(() -> new RuntimeException("Invalid token"));

        if (token.isUsed()) {
            throw new RuntimeException("Token already used");
        }
        if (token.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Token expired");
        }

        User user = token.getUser();
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setRequiresPasswordChange(false);
        userRepository.save(user);

        token.setUsed(true);
        passwordResetTokenRepository.save(token);
    }
}
