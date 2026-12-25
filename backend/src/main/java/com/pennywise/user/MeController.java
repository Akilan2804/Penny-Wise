package com.pennywise.user;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/me")
public class MeController {

    private final UserRepository userRepository;
    private final UserSessionRepository sessionRepository;

    public MeController(UserRepository userRepository, UserSessionRepository sessionRepository) {
        this.userRepository = userRepository;
        this.sessionRepository = sessionRepository;
    }

    public record UpdateProfileRequest(
            String fullName,
            String defaultCurrency,
            Boolean aiConsentEnabled,
            Boolean notifyEmail,
            Boolean notifyPush
    ) {}

    @GetMapping
    public ResponseEntity<Map<String, Object>> getProfile(Authentication auth) {
        UserEntity user = userRepository.findById(auth.getName())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        return ResponseEntity.ok(Map.of(
                "id", user.getId(),
                "email", user.getEmail(),
                "fullName", user.getFullName(),
                "defaultCurrency", user.getDefaultCurrency(),
                "emailVerified", user.isEmailVerified(),
                "aiConsentEnabled", user.isAiConsentEnabled(),
                "notifyEmail", user.isNotifyEmail(),
                "notifyPush", user.isNotifyPush(),
                "role", user.getRole()
        ));
    }

    @PatchMapping
    public ResponseEntity<Map<String, Object>> updateProfile(
            Authentication auth,
            @RequestBody UpdateProfileRequest request
    ) {
        UserEntity user = userRepository.findById(auth.getName())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        if (request.fullName() != null && !request.fullName().isBlank()) {
            user.setFullName(request.fullName().trim());
        }
        if (request.defaultCurrency() != null && request.defaultCurrency().length() == 3) {
            user.setDefaultCurrency(request.defaultCurrency().toUpperCase());
        }
        if (request.aiConsentEnabled() != null) {
            user.setAiConsentEnabled(request.aiConsentEnabled());
        }
        if (request.notifyEmail() != null) {
            user.setNotifyEmail(request.notifyEmail());
        }
        if (request.notifyPush() != null) {
            user.setNotifyPush(request.notifyPush());
        }
        user.setUpdatedAt(Instant.now());
        userRepository.save(user);
        return getProfile(auth);
    }

    @GetMapping("/sessions")
    public ResponseEntity<List<Map<String, Object>>> listSessions(Authentication auth) {
        List<Map<String, Object>> sessions = sessionRepository
                .findByUserIdAndRevokedFalseOrderByLastUsedAtDesc(auth.getName())
                .stream()
                .map(s -> Map.<String, Object>of(
                        "id", s.getId(),
                        "deviceLabel", s.getDeviceLabel() != null ? s.getDeviceLabel() : "Unknown device",
                        "platform", s.getPlatform(),
                        "lastUsedAt", s.getLastUsedAt().toString()
                ))
                .toList();
        return ResponseEntity.ok(sessions);
    }

    @DeleteMapping("/sessions/{sessionId}")
    public ResponseEntity<Void> revokeSession(Authentication auth, @PathVariable String sessionId) {
        UserSessionEntity session = sessionRepository.findById(sessionId)
                .filter(s -> s.getUserId().equals(auth.getName()))
                .orElseThrow(() -> new IllegalArgumentException("Session not found"));
        session.setRevoked(true);
        sessionRepository.save(session);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping
    public ResponseEntity<Void> deleteAccount(Authentication auth) {
        UserEntity user = userRepository.findById(auth.getName())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        sessionRepository.findByUserId(user.getId()).forEach(s -> {
            s.setRevoked(true);
            sessionRepository.save(s);
        });
        user.setEmail("deleted-" + user.getId() + "@pennywise.local");
        user.setFullName("Deleted User");
        user.setAiConsentEnabled(false);
        userRepository.save(user);
        return ResponseEntity.noContent().build();
    }
}
