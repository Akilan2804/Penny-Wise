package com.pennywise.sharing;

import com.pennywise.finance.TransactionEntity;
import com.pennywise.finance.TransactionRepository;
import com.pennywise.workspace.WorkspaceMemberRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/shares")
public class ShareController {

    private final TransactionRepository transactionRepository;
    private final WorkspaceMemberRepository memberRepository;

    public ShareController(
            TransactionRepository transactionRepository,
            WorkspaceMemberRepository memberRepository
    ) {
        this.transactionRepository = transactionRepository;
        this.memberRepository = memberRepository;
    }

    public record ShareRequest(
            @NotBlank String entityType,
            @NotBlank String entityId,
            @NotBlank String workspaceId
    ) {}

    @PostMapping
    @Transactional
    public ResponseEntity<Map<String, Object>> shareRecord(
            Authentication auth,
            @Valid @RequestBody ShareRequest request
    ) {
        memberRepository.findByWorkspaceIdAndUserId(request.workspaceId(), auth.getName())
                .orElseThrow(() -> new IllegalArgumentException("Workspace not found"));

        if ("TRANSACTION".equalsIgnoreCase(request.entityType())) {
            TransactionEntity tx = transactionRepository.findByIdAndOwnerUserId(request.entityId(), auth.getName())
                    .orElseThrow(() -> new IllegalArgumentException("Transaction not found"));
            tx.setWorkspaceId(request.workspaceId());
            tx.setVisibility("SHARED");
            transactionRepository.save(tx);
        } else {
            throw new IllegalArgumentException("Unsupported entityType: " + request.entityType());
        }

        return ResponseEntity.status(201).body(Map.of(
                "entityType", request.entityType().toUpperCase(),
                "entityId", request.entityId(),
                "workspaceId", request.workspaceId(),
                "visibility", "SHARED"
        ));
    }

    @DeleteMapping("/{entityType}/{entityId}")
    @Transactional
    public ResponseEntity<Void> revokeShare(
            Authentication auth,
            @PathVariable String entityType,
            @PathVariable String entityId
    ) {
        if ("TRANSACTION".equalsIgnoreCase(entityType)) {
            TransactionEntity tx = transactionRepository.findByIdAndOwnerUserId(entityId, auth.getName())
                    .orElseThrow(() -> new IllegalArgumentException("Transaction not found"));
            tx.setVisibility("PRIVATE");
            tx.setWorkspaceId(null);
            transactionRepository.save(tx);
        }
        return ResponseEntity.noContent().build();
    }
}
