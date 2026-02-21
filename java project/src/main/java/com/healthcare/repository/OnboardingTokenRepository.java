package com.healthcare.repository;

import com.healthcare.model.OnboardingToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OnboardingTokenRepository extends JpaRepository<OnboardingToken, Long> {

    Optional<OnboardingToken> findByToken(String token);
}
