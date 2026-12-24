package com.pennywise.admin;

import com.pennywise.common.AuditEventEntity;
import com.pennywise.common.AuditEventRepository;
import com.pennywise.user.UserRepository;
import com.pennywise.workspace.WorkspaceRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final UserRepository userRepository;
    private final WorkspaceRepository workspaceRepository;
    private final AuditEventRepository auditEventRepository;

    public AdminController(
            UserRepository userRepository,
            WorkspaceRepository workspaceRepository,
            AuditEventRepository auditEventRepository
    ) {
        this.userRepository = userRepository;
        this.workspaceRepository = workspaceRepository;
        this.auditEventRepository = auditEventRepository;
    }

    @GetMapping("/overview")
    public ResponseEntity<Map<String, Object>> overview() {
        // Strict privacy boundary: exposes counts and metadata only, never private financial records
        return ResponseEntity.ok(Map.of(
                "totalUsers", userRepository.count(),
                "totalWorkspaces", workspaceRepository.count()
        ));
    }

    @GetMapping("/audit")
    public ResponseEntity<List<AuditEventEntity>> recentAudit() {
        return ResponseEntity.ok(auditEventRepository.findTop50ByOrderByCreatedAtDesc());
    }
}
