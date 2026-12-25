package com.pennywise.workspace;

import com.pennywise.auth.JwtService;
import com.pennywise.common.AuditEventEntity;
import com.pennywise.common.AuditEventRepository;
import com.pennywise.common.AuditService;
import com.pennywise.finance.TransactionRepository;
import com.pennywise.notification.NotificationEntity;
import com.pennywise.notification.NotificationRepository;
import com.pennywise.user.UserEntity;
import com.pennywise.user.UserRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/workspaces")
public class WorkspaceController {

    private final WorkspaceRepository workspaceRepository;
    private final WorkspaceMemberRepository memberRepository;
    private final WorkspaceInvitationRepository invitationRepository;
    private final UserRepository userRepository;
    private final AuditEventRepository auditEventRepository;
    private final AuditService auditService;
    private final JwtService jwtService;
    private final NotificationRepository notificationRepository;
    private final TransactionRepository transactionRepository;

    public WorkspaceController(
            WorkspaceRepository workspaceRepository,
            WorkspaceMemberRepository memberRepository,
            WorkspaceInvitationRepository invitationRepository,
            UserRepository userRepository,
            AuditEventRepository auditEventRepository,
            AuditService auditService,
            JwtService jwtService,
            NotificationRepository notificationRepository,
            TransactionRepository transactionRepository
    ) {
        this.workspaceRepository = workspaceRepository;
        this.memberRepository = memberRepository;
        this.invitationRepository = invitationRepository;
        this.userRepository = userRepository;
        this.auditEventRepository = auditEventRepository;
        this.auditService = auditService;
        this.jwtService = jwtService;
        this.notificationRepository = notificationRepository;
        this.transactionRepository = transactionRepository;
    }

    public record CreateWorkspaceRequest(@NotBlank String name, String defaultCurrency) {}
    public record InviteMemberRequest(@Email @NotBlank String email, @NotBlank String role) {}

    @GetMapping
    public ResponseEntity<List<WorkspaceEntity>> list(Authentication auth) {
        return ResponseEntity.ok(workspaceRepository.findForUser(auth.getName()));
    }

    @PostMapping
    @Transactional
    public ResponseEntity<WorkspaceEntity> create(
            Authentication auth,
            @Valid @RequestBody CreateWorkspaceRequest request
    ) {
        // BR-10: A user belongs to at most one active workspace
        if (!workspaceRepository.findForUser(auth.getName()).isEmpty()) {
            throw new IllegalArgumentException("You already belong to an active workspace");
        }
        WorkspaceEntity ws = new WorkspaceEntity();
        ws.setName(request.name().trim());
        ws.setOwnerUserId(auth.getName());
        ws.setDefaultCurrency(request.defaultCurrency() != null ? request.defaultCurrency().toUpperCase() : "USD");
        WorkspaceEntity saved = workspaceRepository.save(ws);

        WorkspaceMemberEntity owner = new WorkspaceMemberEntity();
        owner.setWorkspaceId(saved.getId());
        owner.setUserId(auth.getName());
        owner.setRole("OWNER");
        memberRepository.save(owner);

        return ResponseEntity.status(201).body(saved);
    }

    @GetMapping("/{workspaceId}/members")
    public ResponseEntity<List<Map<String, Object>>> listMembers(
            Authentication auth,
            @PathVariable String workspaceId
    ) {
        memberRepository.findByWorkspaceIdAndUserId(workspaceId, auth.getName())
                .orElseThrow(() -> new IllegalArgumentException("Workspace not found"));

        List<Map<String, Object>> members = memberRepository.findByWorkspaceId(workspaceId)
                .stream()
                .map(m -> {
                    UserEntity u = userRepository.findById(m.getUserId()).orElse(null);
                    return Map.<String, Object>of(
                            "id", m.getId(),
                            "userId", m.getUserId(),
                            "fullName", u != null ? u.getFullName() : "Member",
                            "email", u != null ? u.getEmail() : "",
                            "role", m.getRole(),
                            "joinedAt", m.getJoinedAt().toString()
                    );
                })
                .toList();
        return ResponseEntity.ok(members);
    }

    @PostMapping("/{workspaceId}/invitations")
    @Transactional
    public ResponseEntity<Map<String, Object>> invite(
            Authentication auth,
            @PathVariable String workspaceId,
            @Valid @RequestBody InviteMemberRequest request
    ) {
        WorkspaceMemberEntity actor = memberRepository.findByWorkspaceIdAndUserId(workspaceId, auth.getName())
                .orElseThrow(() -> new IllegalArgumentException("Workspace not found"));
        if (!"OWNER".equals(actor.getRole()) && !"MANAGER".equals(actor.getRole())) {
            throw new IllegalArgumentException("Only owners or managers can invite members");
        }
        // BR-11: A workspace has at most 10 active members
        if (memberRepository.findByWorkspaceId(workspaceId).size() >= 10) {
            throw new IllegalArgumentException("Workspace member limit (10) reached");
        }
        WorkspaceInvitationEntity inv = new WorkspaceInvitationEntity();
        inv.setWorkspaceId(workspaceId);
        inv.setInvitedByUserId(auth.getName());
        inv.setEmail(request.email().trim().toLowerCase());
        inv.setRole(request.role().toUpperCase());
        inv.setTokenHash(jwtService.hashToken(jwtService.generateRandomToken()));
        inv.setExpiresAt(java.time.Instant.now().plus(7, java.time.temporal.ChronoUnit.DAYS));
        WorkspaceInvitationEntity saved = invitationRepository.save(inv);

        userRepository.findByEmailIgnoreCase(inv.getEmail()).ifPresent(invitedUser -> {
            NotificationEntity n = new NotificationEntity();
            n.setUserId(invitedUser.getId());
            n.setType("WORKSPACE_INVITE");
            n.setTitle("Family workspace invitation");
            n.setBody("You were invited as " + inv.getRole() + " to a family workspace.");
            notificationRepository.save(n);
        });

        auditService.record(auth.getName(), workspaceId, "INVITATION", saved.getEmail(),
                "INVITED", "Invited as " + saved.getRole());
        return ResponseEntity.status(201).body(Map.of(
                "id", saved.getId(),
                "workspaceId", workspaceId,
                "email", saved.getEmail(),
                "role", saved.getRole(),
                "status", saved.getStatus()
        ));
    }

    @GetMapping("/invitations/pending")
    public ResponseEntity<List<WorkspaceInvitationEntity>> myPendingInvitations(Authentication auth) {
        UserEntity user = userRepository.findById(auth.getName())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        return ResponseEntity.ok(invitationRepository.findByEmailIgnoreCaseAndStatus(user.getEmail(), "PENDING"));
    }

    @PostMapping("/invitations/{invitationId}/accept")
    @Transactional
    public ResponseEntity<Map<String, Object>> acceptInvitation(
            Authentication auth,
            @PathVariable String invitationId
    ) {
        UserEntity user = userRepository.findById(auth.getName())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        WorkspaceInvitationEntity inv = invitationRepository.findById(invitationId)
                .filter(i -> i.getEmail().equalsIgnoreCase(user.getEmail()) && "PENDING".equals(i.getStatus()))
                .orElseThrow(() -> new IllegalArgumentException("Invitation not found"));

        inv.setStatus("ACCEPTED");
        invitationRepository.save(inv);

        if (memberRepository.findByWorkspaceIdAndUserId(inv.getWorkspaceId(), user.getId()).isEmpty()) {
            if (!workspaceRepository.findForUser(user.getId()).isEmpty()) {
                throw new IllegalArgumentException("You already belong to an active workspace");
            }
            if (memberRepository.findByWorkspaceId(inv.getWorkspaceId()).size() >= 10) {
                throw new IllegalArgumentException("Workspace member limit (10) reached");
            }
            WorkspaceMemberEntity member = new WorkspaceMemberEntity();
            member.setWorkspaceId(inv.getWorkspaceId());
            member.setUserId(user.getId());
            member.setRole(inv.getRole());
            memberRepository.save(member);
        }

        auditService.record(user.getId(), inv.getWorkspaceId(), "MEMBER", user.getId(), "JOINED", "Accepted invitation");
        return ResponseEntity.ok(Map.of("workspaceId", inv.getWorkspaceId(), "status", "ACCEPTED"));
    }

    @GetMapping("/{workspaceId}/audit")
    public ResponseEntity<List<AuditEventEntity>> auditTrail(
            Authentication auth,
            @PathVariable String workspaceId
    ) {
        memberRepository.findByWorkspaceIdAndUserId(workspaceId, auth.getName())
                .orElseThrow(() -> new IllegalArgumentException("Workspace not found"));
        return ResponseEntity.ok(auditEventRepository.findByWorkspaceIdOrderByCreatedAtDesc(workspaceId));
    }

    @DeleteMapping("/{workspaceId}/members/{userId}")
    @Transactional
    public ResponseEntity<Void> removeOrLeave(
            Authentication auth,
            @PathVariable String workspaceId,
            @PathVariable String userId
    ) {
        WorkspaceMemberEntity actor = memberRepository.findByWorkspaceIdAndUserId(workspaceId, auth.getName())
                .orElseThrow(() -> new IllegalArgumentException("Workspace not found"));
        if (!auth.getName().equals(userId) && !"OWNER".equals(actor.getRole())) {
            throw new IllegalArgumentException("Only owners can remove other members");
        }
        WorkspaceMemberEntity target = memberRepository.findByWorkspaceIdAndUserId(workspaceId, userId)
                .orElseThrow(() -> new IllegalArgumentException("Member not found"));
        if ("OWNER".equals(target.getRole())) {
            throw new IllegalArgumentException("Workspace owner cannot leave without transferring ownership");
        }
        memberRepository.delete(target);
        // BR-08: Hide departed member's shared records from workspace while owner keeps private copy
        transactionRepository.findAllOwnedByUser(userId).stream()
                .filter(t -> workspaceId.equals(t.getWorkspaceId()) && "SHARED".equals(t.getVisibility()))
                .forEach(t -> {
                    t.setVisibility("PRIVATE");
                    t.setWorkspaceId(null);
                    transactionRepository.save(t);
                });
        auditService.record(auth.getName(), workspaceId, "MEMBER", userId, "REMOVED", "Left workspace");
        return ResponseEntity.noContent().build();
    }
}
