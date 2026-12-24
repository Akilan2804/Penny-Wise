package com.pennywise.finance;

import com.pennywise.common.MoneyUtils;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/recurring-rules")
public class RecurringRuleController {

    private final RecurringRuleRepository repository;

    public RecurringRuleController(RecurringRuleRepository repository) {
        this.repository = repository;
    }

    public record CreateRecurringRequest(
            @NotBlank String title,
            @NotBlank String amount,
            @NotBlank String type,
            String frequency,
            LocalDate nextRunAt
    ) {}

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> list(Authentication auth) {
        return ResponseEntity.ok(
                repository.findByOwnerUserIdAndActiveTrueOrderByNextRunAtAsc(auth.getName())
                        .stream()
                        .map(r -> Map.<String, Object>of(
                                "id", r.getId(),
                                "title", r.getTitle(),
                                "type", r.getType(),
                                "amount", MoneyUtils.fromMinorUnits(r.getAmountMinor()),
                                "currency", r.getCurrency(),
                                "frequency", r.getFrequency(),
                                "nextRunAt", r.getNextRunAt().toString()
                        ))
                        .toList()
        );
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> create(
            Authentication auth,
            @Valid @RequestBody CreateRecurringRequest request
    ) {
        RecurringRuleEntity r = new RecurringRuleEntity();
        r.setOwnerUserId(auth.getName());
        r.setTitle(request.title().trim());
        r.setType(request.type().toUpperCase());
        r.setAmountMinor(MoneyUtils.toMinorUnits(request.amount()));
        r.setFrequency(request.frequency() != null ? request.frequency().toUpperCase() : "MONTHLY");
        r.setNextRunAt(request.nextRunAt() != null ? request.nextRunAt() : LocalDate.now().plusMonths(1));
        RecurringRuleEntity saved = repository.save(r);
        return ResponseEntity.status(201).body(Map.of(
                "id", saved.getId(),
                "title", saved.getTitle(),
                "amount", MoneyUtils.fromMinorUnits(saved.getAmountMinor()),
                "frequency", saved.getFrequency()
        ));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivate(Authentication auth, @PathVariable String id) {
        repository.findById(id)
                .filter(r -> r.getOwnerUserId().equals(auth.getName()))
                .ifPresent(r -> {
                    r.setActive(false);
                    repository.save(r);
                });
        return ResponseEntity.noContent().build();
    }
}
