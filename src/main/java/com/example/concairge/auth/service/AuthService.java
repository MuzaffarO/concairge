package com.example.concairge.auth.service;

import com.example.concairge.auth.dto.LoginRequest;
import com.example.concairge.auth.dto.RegisterRequest;
import com.example.concairge.auth.dto.TokenResponse;
import com.example.concairge.auth.entity.RefreshToken;
import com.example.concairge.auth.entity.User;
import com.example.concairge.auth.repository.RefreshTokenRepository;
import com.example.concairge.auth.repository.UserRepository;
import com.example.concairge.auth.security.SecurityUser;
import com.example.concairge.common.constants.UserStatus;
import com.example.concairge.common.exception.BusinessException;
import com.example.concairge.common.exception.ConflictException;
import com.example.concairge.common.exception.NotFoundException;
import com.example.concairge.common.exception.UnauthorizedException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final EmailVerificationService emailVerificationService;
    private final AuthenticationManager authenticationManager;

    @Transactional
    public TokenResponse register(RegisterRequest request) {
        log.info("Registering new user: {}", request.getLogin());

        if (userRepository.existsByLogin(request.getLogin())) {
            throw new ConflictException("LOGIN_EXISTS", "Login already exists");
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ConflictException("EMAIL_EXISTS", "Email already exists");
        }

        User user = User.builder()
                .login(request.getLogin())
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .role(request.getRole())
                .status(UserStatus.PENDING_VERIFICATION)
                .emailVerified(false)
                .build();

        user = userRepository.save(user);

        // Create email verification token
        String verificationToken = emailVerificationService.createVerificationToken(user);
        // TODO: Send verification email via NotificationService
        log.info("User registered successfully: {}. Verification token: {}", user.getLogin(), verificationToken);

        // Generate tokens
        SecurityUser securityUser = new SecurityUser(user);
        return generateTokenResponse(securityUser);
    }

    @Transactional
    public TokenResponse login(LoginRequest request) {
        log.info("User attempting login: {}", request.getLogin());

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getLogin(),
                        request.getPassword()
                )
        );

        User user = userRepository.findByLogin(request.getLogin())
                .orElseThrow(() -> new UnauthorizedException("INVALID_CREDENTIALS", "Invalid credentials"));

        if (user.getStatus() == UserStatus.SUSPENDED) {
            throw new BusinessException("Account is suspended");
        }

        SecurityUser securityUser = new SecurityUser(user);
        return generateTokenResponse(securityUser);
    }

    @Transactional
    public TokenResponse refreshToken(String refreshToken) {
        RefreshToken token = refreshTokenRepository.findByToken(refreshToken)
                .orElseThrow(() -> new UnauthorizedException("INVALID_REFRESH_TOKEN", "Invalid refresh token"));

        if (token.getExpiresAt().isBefore(LocalDateTime.now())) {
            refreshTokenRepository.delete(token);
            throw new UnauthorizedException("REFRESH_TOKEN_EXPIRED", "Refresh token expired");
        }

        if (token.getRevokedAt() != null) {
            throw new UnauthorizedException("REFRESH_TOKEN_REVOKED", "Refresh token has been revoked");
        }

        User user = userRepository.findById(token.getUserId())
                .orElseThrow(() -> new NotFoundException("User not found"));

        SecurityUser securityUser = new SecurityUser(user);

        // Revoke old token
        token.setRevokedAt(LocalDateTime.now());
        refreshTokenRepository.save(token);

        // Generate new tokens
        return generateTokenResponse(securityUser);
    }

    @Transactional
    public void logout(String refreshToken) {
        refreshTokenRepository.findByToken(refreshToken)
                .ifPresent(token -> {
                    token.setRevokedAt(LocalDateTime.now());
                    refreshTokenRepository.save(token);
                    log.info("User logged out, refresh token revoked");
                });
    }

    @Transactional
    public void verifyEmail(String token) {
        emailVerificationService.verifyEmail(token);
    }

    private TokenResponse generateTokenResponse(SecurityUser securityUser) {
        String accessToken = jwtService.generateToken(securityUser);
        String refreshTokenString = UUID.randomUUID().toString();

        RefreshToken refreshToken = RefreshToken.builder()
                .token(refreshTokenString)
                .userId(securityUser.getId())
                .expiresAt(LocalDateTime.now().plusDays(7))
                .build();

        refreshTokenRepository.save(refreshToken);

        return TokenResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshTokenString)
                .expiresIn(jwtService.getJwtExpiration())
                .tokenType("Bearer")
                .build();
    }
}
