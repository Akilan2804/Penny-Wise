package com.pennywise.planning;

import com.pennywise.common.MoneyUtils;
import com.pennywise.finance.TransactionEntity;
import com.pennywise.finance.TransactionRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/budgets")
public class BudgetController {

    private final BudgetRepository budgetRepository;
    private final TransactionRepository transactionRepository;

    public BudgetController(BudgetRepository budgetRepository, TransactionRepository transactionRepository) {
        this.budgetRepository = budgetRepository;
        this.transactionRepository = transactionRepository;
    }

    public record CreateBudgetRequest(
            @NotBlank String name,
            @NotBlank String limit,
            String currency,
            String categoryId,
            String workspaceId,
            String visibility,
            Integer alertThresholdPct
    ) {}

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> list(Authentication auth) {
        List<TransactionEntity> visibleTx = transactionRepository.findVisibleToUser(auth.getName());
        List<Map<String, Object>> result = budgetRepository.findVisibleToUser(auth.getName())
                .stream()
                .map(b -> {
                    long spentMinor = visibleTx.stream()
                            .filter(t -> "EXPENSE".equals(t.getType()))
                            .filter(t -> b.getCategoryId() == null || b.getCategoryId().equals(t.getCategoryId()))
                            .mapToLong(TransactionEntity::getAmountMinor)
                            .sum();
                    int pct = b.getLimitMinor() > 0 ? (int) Math.min(999, (spentMinor * 100) / b.getLimitMinor()) : 0;
                    String status = pct >= 100 ? "EXCEEDED" : (pct >= b.getAlertThresholdPct() ? "WARNING" : "ON_TRACK");
                    return Map.<String, Object>of(
                            "id", b.getId(),
                            "name", b.getName(),
                            "limit", MoneyUtils.fromMinorUnits(b.getLimitMinor()),
                            "spent", MoneyUtils.fromMinorUnits(spentMinor),
                            "percentUsed", pct,
                            "status", status,
                            "currency", b.getCurrency(),
                            "visibility", b.getVisibility(),
                            "alertThresholdPct", b.getAlertThresholdPct()
                    );
                })
                .toList();
        return ResponseEntity.ok(result);
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> create(
            Authentication auth,
            @Valid @RequestBody CreateBudgetRequest request
    ) {
        BudgetEntity b = new BudgetEntity();
        b.setOwnerUserId(auth.getName());
        b.setName(request.name().trim());
        b.setLimitMinor(MoneyUtils.toMinorUnits(request.limit()));
        b.setCurrency(request.currency() != null ? request.currency().toUpperCase() : "USD");
        b.setCategoryId(request.categoryId());
        b.setWorkspaceId(request.workspaceId());
        b.setVisibility("SHARED".equalsIgnoreCase(request.visibility()) && request.workspaceId() != null
                ? "SHARED" : "PRIVATE");
        b.setAlertThresholdPct(request.alertThresholdPct() != null ? request.alertThresholdPct() : 80);
        BudgetEntity saved = budgetRepository.save(b);
        return ResponseEntity.status(201).body(Map.of(
                "id", saved.getId(),
                "name", saved.getName(),
                "limit", MoneyUtils.fromMinorUnits(saved.getLimitMinor()),
                "currency", saved.getCurrency(),
                "visibility", saved.getVisibility()
        ));
    }
}
