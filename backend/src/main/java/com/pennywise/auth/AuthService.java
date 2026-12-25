package com.pennywise.auth;

import com.pennywise.notification.EmailService;
import com.pennywise.user.UserEntity;
import com.pennywise.user.UserRepository;
import com.pennywise.user.UserSessionEntity;
import com.pennywise.user.UserSessionRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
public class AuthService {

    public record AuthTokens(
            String accessToken,
            String refreshToken,
            String userId,
            String email,
            String fullName,
            String defaultCurrency,
            boolean aiConsentEnabled
    ) {}

    private final UserRepository userRepository;
    private final UserSessionRepository sessionRepository;
    private final VerificationTokenRepository verificationTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final EmailService emailService;
    private final long refreshTtlDays;

    public AuthService(
            UserRepository userRepository,
            UserSessionRepository sessionRepository,
            VerificationTokenRepository verificationTokenRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            EmailService emailService,
            @Value("${pennywise.jwt.refresh-token-ttl-days:30}") long refreshTtlDays
    ) {
        this.userRepository = userRepository;
        this.sessionRepository = sessionRepository;
        this.verificationTokenRepository = verificationTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.emailService = emailService;
        this.refreshTtlDays = refreshTtlDays;
    }

    @Transactional
    public AuthTokens register(String email, String password, String fullName, String platform, String deviceLabel) {
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException("An account with this email already exists");
        }
        UserEntity user = new UserEntity();
        user.setEmail(email.trim().toLowerCase());
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setFullName(fullName.trim());
        userRepository.save(user);
        String verifyToken = createVerificationToken(user.getEmail(), "EMAIL_VERIFY");
        emailService.sendVerificationEmail(user.getEmail(), verifyToken);
        return issueSessionTokens(user, platform, deviceLabel);
    }

    @Transactional
    public AuthTokens login(String email, String password, String platform, String deviceLabel) {
        UserEntity user = userRepository.findByEmailIgnoreCase(email.trim())
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));
        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid email or password");
        }
        return issueSessionTokens(user, platform, deviceLabel);
    }

    @Transactional
    public AuthTokens refresh(String rawRefreshToken, String platform) {
        if (rawRefreshToken == null || rawRefreshToken.isBlank()) {
            throw new IllegalArgumentException("Missing refresh token");
        }
        String hash = jwtService.hashToken(rawRefreshToken);
        UserSessionEntity session = sessionRepository.findByRefreshTokenHash(hash)
                .orElseThrow(() -> new IllegalArgumentException("Invalid refresh token"));

        if (session.isRevoked() || session.getExpiresAt().isBefore(Instant.now())) {
            // Reuse of a rotated/revoked token revokes all active sessions for the user
            sessionRepository.findByUserId(session.getUserId()).forEach(s -> {
                s.setRevoked(true);
                sessionRepository.save(s);
            });
            throw new IllegalArgumentException("Session expired or revoked");
        }

        UserEntity user = userRepository.findById(session.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        String nextRawRefresh = jwtService.generateRandomToken();
        session.setRefreshTokenHash(jwtService.hashToken(nextRawRefresh));
        session.setLastUsedAt(Instant.now());
        session.setExpiresAt(Instant.now().plus(refreshTtlDays, ChronoUnit.DAYS));
        sessionRepository.save(session);

        String access = jwtService.generateAccessToken(user.getId(), user.getEmail(), user.getRole());
        return new AuthTokens(access, nextRawRefresh, user.getId(), user.getEmail(), user.getFullName(), user.getDefaultCurrency(), user.isAiConsentEnabled());
    }

    @Transactional
    public void logout(String rawRefreshToken) {
        if (rawRefreshToken == null || rawRefreshToken.isBlank()) {
            return;
        }
        String hash = jwtService.hashToken(rawRefreshToken);
        sessionRepository.findByRefreshTokenHash(hash).ifPresent(session -> {
            session.setRevoked(true);
            sessionRepository.save(session);
        });
    }

    private AuthTokens issueSessionTokens(UserEntity user, String platform, String deviceLabel) {
        String rawRefresh = jwtService.generateRandomToken();
        UserSessionEntity session = new UserSessionEntity();
        session.setUserId(user.getId());
        session.setRefreshTokenHash(jwtService.hashToken(rawRefresh));
        session.setPlatform(platform != null && !platform.isBlank() ? platform : "web");
        session.setDeviceLabel(deviceLabel != null && !deviceLabel.isBlank() ? deviceLabel : "Browser");
        session.setExpiresAt(Instant.now().plus(refreshTtlDays, ChronoUnit.DAYS));
        sessionRepository.save(session);

        String access = jwtService.generateAccessToken(user.getId(), user.getEmail(), user.getRole());
        return new AuthTokens(access, rawRefresh, user.getId(), user.getEmail(), user.getFullName(), user.getDefaultCurrency(), user.isAiConsentEnabled());
    }

    @Transactional
    public String createVerificationToken(String email, String purpose) {
        UserEntity user = userRepository.findByEmailIgnoreCase(email.trim())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        String raw = jwtService.generateRandomToken();
        VerificationTokenEntity vt = new VerificationTokenEntity();
        vt.setUserId(user.getId());
        vt.setTokenHash(jwtService.hashToken(raw));
        vt.setPurpose(purpose);
        vt.setExpiresAt(Instant.now().plus(24, ChronoUnit.HOURS));
        verificationTokenRepository.save(vt);
        return raw;
    }

    @Transactional
    public void verifyEmail(String rawToken) {
        VerificationTokenEntity vt = verificationTokenRepository
                .findByTokenHashAndPurpose(jwtService.hashToken(rawToken), "EMAIL_VERIFY")
                .orElseThrow(() -> new IllegalArgumentException("Invalid verification token"));
        if (vt.getUsedAt() != null || vt.getExpiresAt().isBefore(Instant.now())) {
            throw new IllegalArgumentException("Verification token expired or already used");
        }
        UserEntity user = userRepository.findById(vt.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        user.setEmailVerified(true);
        userRepository.save(user);
        vt.setUsedAt(Instant.now());
        verificationTokenRepository.save(vt);
    }

    @Transactional
    public void resetPassword(String rawToken, String newPassword) {
        VerificationTokenEntity vt = verificationTokenRepository
                .findByTokenHashAndPurpose(jwtService.hashToken(rawToken), "PASSWORD_RESET")
                .orElseThrow(() -> new IllegalArgumentException("Invalid reset token"));
        if (vt.getUsedAt() != null || vt.getExpiresAt().isBefore(Instant.now())) {
            throw new IllegalArgumentException("Reset token expired or already used");
        }
        UserEntity user = userRepository.findById(vt.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        vt.setUsedAt(Instant.now());
        verificationTokenRepository.save(vt);
        sessionRepository.findByUserId(user.getId()).forEach(s -> {
            s.setRevoked(true);
            sessionRepository.save(s);
        });
    }
}
