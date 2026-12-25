package com.pennywise.notification;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;
    private final String smtpHost;
    private final String fromAddress;
    private final String appUrl;

    public EmailService(
            JavaMailSender mailSender,
            @Value("${spring.mail.host:}") String smtpHost,
            @Value("${pennywise.mail.from:no-reply@pennywise.app}") String fromAddress,
            @Value("${pennywise.app-url:http://localhost:5173}") String appUrl
    ) {
        this.mailSender = mailSender;
        this.smtpHost = smtpHost;
        this.fromAddress = fromAddress;
        this.appUrl = appUrl;
    }

    @Async
    public void sendVerificationEmail(String to, String rawToken) {
        String link = appUrl + "/?verifyToken=" + rawToken;
        send(to, "Verify your PennyWise email", "Click to verify your email: " + link);
    }

    @Async
    public void sendPasswordResetEmail(String to, String rawToken) {
        String link = appUrl + "/?resetToken=" + rawToken;
        send(to, "Reset your PennyWise password", "Click to reset your password: " + link);
    }

    private void send(String to, String subject, String body) {
        if (smtpHost == null || smtpHost.isBlank()) {
            log.info("SMTP not configured; skipping email to {} ({})", to, subject);
            return;
        }
        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setFrom(fromAddress);
            msg.setTo(to);
            msg.setSubject(subject);
            msg.setText(body);
            mailSender.send(msg);
        } catch (Exception ex) {
            log.warn("Failed to send email to {}: {}", to, ex.getMessage());
        }
    }
}
