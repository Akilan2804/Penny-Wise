package com.pennywise.ai;

import com.pennywise.common.MoneyUtils;
import com.pennywise.finance.TransactionEntity;
import com.pennywise.finance.TransactionRepository;
import com.pennywise.user.UserEntity;
import com.pennywise.user.UserRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.YearMonth;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/ai")
public class AiController {

    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;

    public AiController(UserRepository userRepository, TransactionRepository transactionRepository) {
        this.userRepository = userRepository;
        this.transactionRepository = transactionRepository;
    }

    public record AskRequest(@NotBlank String prompt, Boolean includeWorkspaceContext) {}

    @PostMapping("/messages")
    public ResponseEntity<Map<String, Object>> ask(
            Authentication auth,
            @Valid @RequestBody AskRequest request
    ) {
        UserEntity user = userRepository.findById(auth.getName())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (!user.isAiConsentEnabled()) {
            return ResponseEntity.status(403).body(Map.of(
                    "error", "AI_CONSENT_REQUIRED",
                    "message", "Enable AI Finance Assistant in Privacy & Consent settings before asking questions."
            ));
        }

        boolean includeWorkspace = Boolean.TRUE.equals(request.includeWorkspaceContext());
        List<TransactionEntity> authorized = transactionRepository.findVisibleToUser(auth.getName())
                .stream()
                .filter(t -> includeWorkspace || t.getOwnerUserId().equals(auth.getName()))
                .toList();

        long income = authorized.stream().filter(t -> "INCOME".equals(t.getType())).mapToLong(TransactionEntity::getAmountMinor).sum();
        long expense = authorized.stream().filter(t -> "EXPENSE".equals(t.getType())).mapToLong(TransactionEntity::getAmountMinor).sum();
        String period = YearMonth.now().toString();

        String reply = String.format(
                "Based on your authorized records for %s (%s): total income is %s %s and total expenses are %s %s (net %s %s across %d transactions).",
                period,
                includeWorkspace ? "Personal + Shared Workspace" : "Personal only",
                MoneyUtils.fromMinorUnits(income), user.getDefaultCurrency(),
                MoneyUtils.fromMinorUnits(expense), user.getDefaultCurrency(),
                MoneyUtils.fromMinorUnits(income - expense), user.getDefaultCurrency(),
                authorized.size()
        );

        return ResponseEntity.ok(Map.of(
                "reply", reply,
                "sourcePeriod", period,
                "scope", includeWorkspace ? "PERSONAL_AND_SHARED" : "PERSONAL_ONLY",
                "recordCount", authorized.size(),
                "suggestionOnly", true
        ));
    }
}
