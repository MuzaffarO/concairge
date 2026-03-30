package com.example.concairge.auth.service;

import com.example.concairge.auth.entity.EmailVerificationToken;
import com.example.concairge.auth.entity.User;
import com.example.concairge.auth.repository.EmailVerificationTokenRepository;
import com.example.concairge.auth.repository.UserRepository;
import com.example.concairge.common.constants.UserStatus;
import com.example.concairge.common.exception.BusinessException;
import com.example.concairge.common.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailVerificationService {

    private final EmailVerificationTokenRepository tokenRepository;
    private final UserRepository userRepository;

    @Value("${app.base-url}")
    private String baseUrl;

    @Transactional
    public String createVerificationToken(User user) {
        // Delete any existing tokens for this user
        tokenRepository.deleteByUserId(user.getId());

        String token = UUID.randomUUID().toString();
        EmailVerificationToken verificationToken = EmailVerificationToken.builder()
                .token(token)
                .userId(user.getId())
                .expiresAt(LocalDateTime.now().plusHours(24))
                .build();

        tokenRepository.save(verificationToken);
        log.info("Created email verification token for user: {}", user.getLogin());

        return token;
    }

    @Transactional
    public void verifyEmail(String token) {
        EmailVerificationToken verificationToken = tokenRepository.findByToken(token)
                .orElseThrow(() -> new NotFoundException("Invalid verification token"));

        if (verificationToken.getUsedAt() != null) {
            throw new BusinessException("Token has already been used");
        }

        if (verificationToken.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new BusinessException("Token has expired");
        }

        User user = userRepository.findById(verificationToken.getUserId())
                .orElseThrow(() -> new NotFoundException("User not found"));

        user.setEmailVerified(true);
        if (user.getStatus() == UserStatus.PENDING_VERIFICATION) {
            user.setStatus(UserStatus.ACTIVE);
        }

        verificationToken.setUsedAt(LocalDateTime.now());

        userRepository.save(user);
        tokenRepository.save(verificationToken);

        log.info("Email verified for user: {}", user.getLogin());
    }

    public String generateVerificationLink(String token) {
        return baseUrl + "/api/v1/auth/verify-email?token=" + token;
    }

    @Transactional
    public void resendVerificationEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("User not found"));

        if (user.getEmailVerified()) {
            throw new BusinessException("Email is already verified");
        }

        String token = createVerificationToken(user);
        // In a real application, send email here via NotificationService
        log.info("Verification email resent to: {}", email);
    }
}
