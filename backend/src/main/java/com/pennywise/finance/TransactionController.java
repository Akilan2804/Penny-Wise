package com.pennywise.finance;

import com.pennywise.common.MoneyUtils;
import com.pennywise.planning.BudgetAlertService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/transactions")
public class TransactionController {

    private final TransactionRepository transactionRepository;
    private final BudgetAlertService budgetAlertService;

    public TransactionController(
            TransactionRepository transactionRepository,
            BudgetAlertService budgetAlertService
    ) {
        this.transactionRepository = transactionRepository;
        this.budgetAlertService = budgetAlertService;
    }

    public record CreateTransactionRequest(
            @NotBlank String type,
            @NotBlank String amount,
            String currency,
            @NotBlank String title,
            String categoryId,
            String workspaceId,
            String visibility,
            String notes,
            Instant occurredAt
    ) {}

    public record UpdateTransactionRequest(
            String title,
            String amount,
            String categoryId,
            String notes,
            String visibility
    ) {}

    public record TransactionDto(
            String id,
            String ownerUserId,
            String workspaceId,
            String categoryId,
            String type,
            String amount,
            String currency,
            String title,
            String notes,
            String occurredAt,
            String visibility,
            long version
    ) {
        static TransactionDto from(TransactionEntity e) {
            return new TransactionDto(
                    e.getId(),
                    e.getOwnerUserId(),
                    e.getWorkspaceId(),
                    e.getCategoryId(),
                    e.getType(),
                    MoneyUtils.fromMinorUnits(e.getAmountMinor()),
                    e.getCurrency(),
                    e.getTitle(),
                    e.getNotes(),
                    e.getOccurredAt().toString(),
                    e.getVisibility(),
                    e.getVersion()
            );
        }
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> listTransactions(
            Authentication auth,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String visibility,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "false") boolean includeDeleted
    ) {
        List<TransactionEntity> source = includeDeleted
                ? transactionRepository.findAllOwnedByUser(auth.getName())
                : transactionRepository.findVisibleToUser(auth.getName());

        List<TransactionDto> items = source
                .stream()
                .filter(t -> !includeDeleted || t.isDeleted())
                .filter(t -> type == null || t.getType().equalsIgnoreCase(type))
                .filter(t -> visibility == null || t.getVisibility().equalsIgnoreCase(visibility))
                .filter(t -> search == null || search.isBlank()
                        || t.getTitle().toLowerCase().contains(search.toLowerCase()))
                .map(TransactionDto::from)
                .toList();

        return ResponseEntity.ok(Map.of("items", items));
    }

    @PostMapping
    @Transactional
    public ResponseEntity<TransactionDto> createTransaction(
            Authentication auth,
            @Valid @RequestBody CreateTransactionRequest request
    ) {
        TransactionEntity entity = new TransactionEntity();
        entity.setOwnerUserId(auth.getName());
        entity.setType(request.type().toUpperCase());
        entity.setAmountMinor(MoneyUtils.toMinorUnits(request.amount()));
        entity.setCurrency(request.currency() != null ? request.currency().toUpperCase() : "USD");
        entity.setTitle(request.title().trim());
        entity.setCategoryId(request.categoryId());
        entity.setWorkspaceId(request.workspaceId());
        entity.setVisibility("SHARED".equalsIgnoreCase(request.visibility()) && request.workspaceId() != null
                ? "SHARED" : "PRIVATE");
        entity.setNotes(request.notes());
        entity.setOccurredAt(request.occurredAt() != null ? request.occurredAt() : Instant.now());

        TransactionEntity saved = transactionRepository.save(entity);
        if ("EXPENSE".equals(saved.getType())) {
            budgetAlertService.checkAlertsForUser(auth.getName());
        }
        return ResponseEntity.status(201).body(TransactionDto.from(saved));
    }

    @PatchMapping("/{id}")
    @Transactional
    public ResponseEntity<TransactionDto> updateTransaction(
            Authentication auth,
            @PathVariable String id,
            @RequestBody UpdateTransactionRequest request
    ) {
        TransactionEntity entity = transactionRepository.findByIdAndOwnerUserId(id, auth.getName())
                .orElseThrow(() -> new IllegalArgumentException("Transaction not found"));
        if (request.title() != null && !request.title().isBlank()) {
            entity.setTitle(request.title().trim());
        }
        if (request.amount() != null && !request.amount().isBlank()) {
            entity.setAmountMinor(MoneyUtils.toMinorUnits(request.amount()));
        }
        if (request.categoryId() != null) {
            entity.setCategoryId(request.categoryId());
        }
        if (request.notes() != null) {
            entity.setNotes(request.notes());
        }
        if (request.visibility() != null) {
            entity.setVisibility(request.visibility().toUpperCase());
        }
        entity.setUpdatedAt(Instant.now());
        return ResponseEntity.ok(TransactionDto.from(transactionRepository.save(entity)));
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<Void> deleteTransaction(Authentication auth, @PathVariable String id) {
        TransactionEntity entity = transactionRepository.findByIdAndOwnerUserId(id, auth.getName())
                .orElseThrow(() -> new IllegalArgumentException("Transaction not found"));
        entity.setDeleted(true);
        // BR-14: Deleting a shared transaction revokes its shares in the same operation
        entity.setVisibility("PRIVATE");
        entity.setWorkspaceId(null);
        entity.setUpdatedAt(Instant.now());
        transactionRepository.save(entity);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/restore")
    @Transactional
    public ResponseEntity<TransactionDto> restoreTransaction(Authentication auth, @PathVariable String id) {
        TransactionEntity entity = transactionRepository.findByIdAndOwnerUserId(id, auth.getName())
                .orElseThrow(() -> new IllegalArgumentException("Transaction not found"));
        entity.setDeleted(false);
        entity.setUpdatedAt(Instant.now());
        return ResponseEntity.ok(TransactionDto.from(transactionRepository.save(entity)));
    }

    @GetMapping("/export")
    public ResponseEntity<String> exportCsv(Authentication auth) {
        StringBuilder sb = new StringBuilder("id,occurredAt,type,title,amount,currency,visibility\n");
        for (TransactionEntity t : transactionRepository.findVisibleToUser(auth.getName())) {
            sb.append(String.format("%s,%s,%s,\"%s\",%s,%s,%s\n",
                    t.getId(),
                    t.getOccurredAt(),
                    t.getType(),
                    t.getTitle().replace("\"", "\"\""),
                    MoneyUtils.fromMinorUnits(t.getAmountMinor()),
                    t.getCurrency(),
                    t.getVisibility()));
        }
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=pennywise-transactions.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(sb.toString());
    }

    @PostMapping("/import")
    @Transactional
    public ResponseEntity<Map<String, Object>> importCsv(
            Authentication auth,
            @RequestBody List<CreateTransactionRequest> rows
    ) {
        int imported = 0;
        for (CreateTransactionRequest row : rows) {
            TransactionEntity entity = new TransactionEntity();
            entity.setOwnerUserId(auth.getName());
            entity.setType(row.type().toUpperCase());
            entity.setAmountMinor(MoneyUtils.toMinorUnits(row.amount()));
            entity.setCurrency(row.currency() != null ? row.currency().toUpperCase() : "USD");
            entity.setTitle(row.title().trim());
            entity.setVisibility("PRIVATE");
            entity.setOccurredAt(row.occurredAt() != null ? row.occurredAt() : Instant.now());
            transactionRepository.save(entity);
            imported++;
        }
        return ResponseEntity.status(201).body(Map.of("imported", imported));
    }
}
