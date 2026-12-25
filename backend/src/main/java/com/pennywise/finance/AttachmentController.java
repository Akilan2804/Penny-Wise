package com.pennywise.finance;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/transactions/{transactionId}/attachments")
public class AttachmentController {

    private final AttachmentRepository attachmentRepository;
    private final TransactionRepository transactionRepository;

    public AttachmentController(AttachmentRepository attachmentRepository, TransactionRepository transactionRepository) {
        this.attachmentRepository = attachmentRepository;
        this.transactionRepository = transactionRepository;
    }

    public record CreateAttachmentRequest(
            @NotBlank String fileName,
            @NotBlank String contentType,
            long sizeBytes
    ) {}

    @GetMapping
    public ResponseEntity<List<AttachmentEntity>> list(
            Authentication auth,
            @PathVariable String transactionId
    ) {
        transactionRepository.findByIdAndOwnerUserId(transactionId, auth.getName())
                .orElseThrow(() -> new IllegalArgumentException("Transaction not found"));
        return ResponseEntity.ok(attachmentRepository.findByTransactionIdOrderByCreatedAtDesc(transactionId));
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> registerAttachment(
            Authentication auth,
            @PathVariable String transactionId,
            @Valid @RequestBody CreateAttachmentRequest request
    ) {
        transactionRepository.findByIdAndOwnerUserId(transactionId, auth.getName())
                .orElseThrow(() -> new IllegalArgumentException("Transaction not found"));

        AttachmentEntity att = new AttachmentEntity();
        att.setTransactionId(transactionId);
        att.setOwnerUserId(auth.getName());
        att.setFileName(request.fileName().trim());
        att.setContentType(request.contentType());
        att.setSizeBytes(request.sizeBytes());
        att.setStorageKey("attachments/" + auth.getName() + "/" + transactionId + "/" + UUID.randomUUID());
        AttachmentEntity saved = attachmentRepository.save(att);

        return ResponseEntity.status(201).body(Map.of(
                "id", saved.getId(),
                "storageKey", saved.getStorageKey(),
                "fileName", saved.getFileName()
        ));
    }
}
