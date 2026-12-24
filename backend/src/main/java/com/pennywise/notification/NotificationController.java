package com.pennywise.notification;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class NotificationController {

    private final NotificationRepository notificationRepository;

    public NotificationController(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @GetMapping("/notifications")
    public ResponseEntity<List<NotificationEntity>> list(Authentication auth) {
        return ResponseEntity.ok(notificationRepository.findByUserIdOrderByCreatedAtDesc(auth.getName()));
    }

    @PostMapping("/notifications/{id}/read")
    public ResponseEntity<Void> markRead(Authentication auth, @PathVariable String id) {
        notificationRepository.findById(id)
                .filter(n -> n.getUserId().equals(auth.getName()))
                .ifPresent(n -> {
                    n.setReadFlag(true);
                    notificationRepository.save(n);
                });
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/devices")
    public ResponseEntity<Map<String, Object>> registerDevice(
            Authentication auth,
            @RequestBody Map<String, String> body
    ) {
        return ResponseEntity.status(201).body(Map.of(
                "userId", auth.getName(),
                "platform", body.getOrDefault("platform", "web"),
                "registered", true
        ));
    }
}
