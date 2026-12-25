package com.pennywise.auth;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private static final String REFRESH_COOKIE = "pw_refresh";

    private final AuthService authService;
    private final com.pennywise.notification.EmailService emailService;
    private final boolean secureCookie;

    public AuthController(
            AuthService authService,
            com.pennywise.notification.EmailService emailService,
            @org.springframework.beans.factory.annotation.Value("${pennywise.cookie.secure:false}") boolean secureCookie
    ) {
        this.authService = authService;
        this.emailService = emailService;
        this.secureCookie = secureCookie;
    }

    public record RegisterRequest(
            @Email @NotBlank String email,
            @NotBlank @Size(min = 10, max = 128) String password,
            @NotBlank @Size(max = 120) String fullName,
            String deviceLabel
    ) {}

    public record LoginRequest(
            @Email @NotBlank String email,
            @NotBlank String password,
            String deviceLabel
    ) {}

    public record RefreshRequest(String refreshToken) {}
    public record TokenRequest(@NotBlank String token) {}
    public record ForgotPasswordRequest(@Email @NotBlank String email) {}
    public record ResetPasswordRequest(@NotBlank String token, @NotBlank @Size(min = 10, max = 128) String newPassword) {}

    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(
            @Valid @RequestBody RegisterRequest request,
            @RequestHeader(value = "X-Platform", defaultValue = "web") String platform,
            HttpServletResponse response
    ) {
        AuthService.AuthTokens tokens = authService.register(
                request.email(), request.password(), request.fullName(), platform, request.deviceLabel()
        );
        return buildAuthResponse(201, tokens, platform, response);
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(
            @Valid @RequestBody LoginRequest request,
            @RequestHeader(value = "X-Platform", defaultValue = "web") String platform,
            HttpServletResponse response
    ) {
        AuthService.AuthTokens tokens = authService.login(
                request.email(), request.password(), platform, request.deviceLabel()
        );
        return buildAuthResponse(200, tokens, platform, response);
    }

    @PostMapping("/refresh")
    public ResponseEntity<Map<String, Object>> refresh(
            @CookieValue(value = REFRESH_COOKIE, required = false) String cookieToken,
            @RequestBody(required = false) RefreshRequest body,
            @RequestHeader(value = "X-Platform", defaultValue = "web") String platform,
            HttpServletResponse response
    ) {
        boolean isNative = "android".equalsIgnoreCase(platform) || "ios".equalsIgnoreCase(platform);
        String rawToken = isNative && body != null ? body.refreshToken() : cookieToken;
        AuthService.AuthTokens tokens = authService.refresh(rawToken, platform);
        return buildAuthResponse(200, tokens, platform, response);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @CookieValue(value = REFRESH_COOKIE, required = false) String cookieToken,
            @RequestBody(required = false) RefreshRequest body,
            @RequestHeader(value = "X-Platform", defaultValue = "web") String platform,
            HttpServletResponse response
    ) {
        boolean isNative = "android".equalsIgnoreCase(platform) || "ios".equalsIgnoreCase(platform);
        String rawToken = isNative && body != null ? body.refreshToken() : cookieToken;
        authService.logout(rawToken);
        ResponseCookie clearCookie = ResponseCookie.from(REFRESH_COOKIE, "")
                .httpOnly(true)
                .secure(secureCookie)
                .sameSite(secureCookie ? "None" : "Lax")
                .path("/api/v1/auth")
                .maxAge(0)
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, clearCookie.toString());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/verify-email")
    public ResponseEntity<Map<String, Object>> verifyEmail(@Valid @RequestBody TokenRequest request) {
        authService.verifyEmail(request.token());
        return ResponseEntity.ok(Map.of("verified", true));
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<Map<String, Object>> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        try {
            String token = authService.createVerificationToken(request.email(), "PASSWORD_RESET");
            emailService.sendPasswordResetEmail(request.email(), token);
        } catch (IllegalArgumentException ignored) {
            // Do not leak account existence
        }
        return ResponseEntity.ok(Map.of("message", "If that email exists, a reset link has been sent."));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<Map<String, Object>> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        authService.resetPassword(request.token(), request.newPassword());
        return ResponseEntity.ok(Map.of("reset", true));
    }

    private ResponseEntity<Map<String, Object>> buildAuthResponse(
            int status, AuthService.AuthTokens tokens, String platform, HttpServletResponse response
    ) {
        boolean isNative = "android".equalsIgnoreCase(platform) || "ios".equalsIgnoreCase(platform);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("accessToken", tokens.accessToken());
        body.put("user", Map.of(
                "id", tokens.userId(),
                "email", tokens.email(),
                "fullName", tokens.fullName(),
                "defaultCurrency", tokens.defaultCurrency(),
                "aiConsentEnabled", tokens.aiConsentEnabled()
        ));
        if (isNative) {
            body.put("refreshToken", tokens.refreshToken());
        } else {
            ResponseCookie cookie = ResponseCookie.from(REFRESH_COOKIE, tokens.refreshToken())
                    .httpOnly(true)
                    .secure(secureCookie)
                    .sameSite(secureCookie ? "None" : "Lax")
                    .path("/api/v1/auth")
                    .maxAge(Duration.ofDays(30))
                    .build();
            response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
        }
        return ResponseEntity.status(status).body(body);
    }
}
