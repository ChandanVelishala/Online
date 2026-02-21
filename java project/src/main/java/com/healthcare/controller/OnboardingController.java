package com.healthcare.controller;

import com.healthcare.model.OnboardingToken;
import com.healthcare.repository.OnboardingTokenRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth/onboarding")
@CrossOrigin(origins = "*")
public class OnboardingController {

    @Autowired
    private OnboardingTokenRepository onboardingTokenRepository;

    @GetMapping("/validate")
    public ResponseEntity<Void> validate(@RequestParam String token) {
        Optional<OnboardingToken> opt = onboardingTokenRepository.findByToken(token);
        if (opt.isEmpty()) return ResponseEntity.badRequest().build();
        OnboardingToken t = opt.get();
        if (t.isUsed()) return ResponseEntity.badRequest().build();
        if (t.getExpiresAt().isBefore(LocalDateTime.now())) return ResponseEntity.badRequest().build();
        return ResponseEntity.ok().build();
    }
}
