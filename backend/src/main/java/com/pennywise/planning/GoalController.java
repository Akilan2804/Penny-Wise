package com.pennywise.planning;

import com.pennywise.common.MoneyUtils;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/goals")
public class GoalController {

    private final GoalRepository goalRepository;
    private final GoalContributionRepository contributionRepository;

    public GoalController(GoalRepository goalRepository, GoalContributionRepository contributionRepository) {
        this.goalRepository = goalRepository;
        this.contributionRepository = contributionRepository;
    }

    public record CreateGoalRequest(
            @NotBlank String name,
            @NotBlank String target,
            String currency,
            LocalDate targetDate,
            String workspaceId,
            String visibility
    ) {}

    public record ContributeRequest(@NotBlank String amount, String note) {}

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> list(Authentication auth) {
        List<Map<String, Object>> result = goalRepository.findVisibleToUser(auth.getName())
                .stream()
                .map(g -> {
                    int pct = g.getTargetMinor() > 0
                            ? (int) Math.min(100, (g.getCurrentMinor() * 100) / g.getTargetMinor()) : 0;
                    return Map.<String, Object>of(
                            "id", g.getId(),
                            "name", g.getName(),
                            "target", MoneyUtils.fromMinorUnits(g.getTargetMinor()),
                            "current", MoneyUtils.fromMinorUnits(g.getCurrentMinor()),
                            "percentComplete", pct,
                            "currency", g.getCurrency(),
                            "targetDate", g.getTargetDate() != null ? g.getTargetDate().toString() : "",
                            "visibility", g.getVisibility()
                    );
                })
                .toList();
        return ResponseEntity.ok(result);
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> create(
            Authentication auth,
            @Valid @RequestBody CreateGoalRequest request
    ) {
        GoalEntity g = new GoalEntity();
        g.setOwnerUserId(auth.getName());
        g.setName(request.name().trim());
        g.setTargetMinor(MoneyUtils.toMinorUnits(request.target()));
        g.setCurrency(request.currency() != null ? request.currency().toUpperCase() : "USD");
        g.setTargetDate(request.targetDate());
        g.setWorkspaceId(request.workspaceId());
        g.setVisibility("SHARED".equalsIgnoreCase(request.visibility()) && request.workspaceId() != null
                ? "SHARED" : "PRIVATE");
        GoalEntity saved = goalRepository.save(g);
        return ResponseEntity.status(201).body(Map.of(
                "id", saved.getId(),
                "name", saved.getName(),
                "target", MoneyUtils.fromMinorUnits(saved.getTargetMinor()),
                "current", "0.00",
                "visibility", saved.getVisibility()
        ));
    }

    @PostMapping("/{id}/contributions")
    @Transactional
    public ResponseEntity<Map<String, Object>> contribute(
            Authentication auth,
            @PathVariable String id,
            @Valid @RequestBody ContributeRequest request
    ) {
        GoalEntity goal = goalRepository.findVisibleToUser(auth.getName()).stream()
                .filter(g -> g.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Goal not found"));

        long amountMinor = MoneyUtils.toMinorUnits(request.amount());
        GoalContributionEntity contrib = new GoalContributionEntity();
        contrib.setGoalId(goal.getId());
        contrib.setContributorUserId(auth.getName());
        contrib.setAmountMinor(amountMinor);
        contrib.setNote(request.note());
        contributionRepository.save(contrib);

        goal.setCurrentMinor(goal.getCurrentMinor() + amountMinor);
        goalRepository.save(goal);

        return ResponseEntity.status(201).body(Map.of(
                "goalId", goal.getId(),
                "current", MoneyUtils.fromMinorUnits(goal.getCurrentMinor())
        ));
    }
}
