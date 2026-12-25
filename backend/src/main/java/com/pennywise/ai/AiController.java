package com.pennywise.ai;

import com.pennywise.common.MoneyUtils;
import com.pennywise.finance.TransactionEntity;
import com.pennywise.finance.TransactionRepository;
import com.pennywise.user.UserEntity;
import com.pennywise.user.UserRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;

import java.time.YearMonth;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/ai")
public class AiController {

    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;
    private final String openAiKey;
    private final String openAiModel;

    public AiController(
            UserRepository userRepository,
            TransactionRepository transactionRepository,
            @Value("${SPRING_AI_OPENAI_API_KEY:}") String openAiKey,
            @Value("${pennywise.ai.model:gpt-4o-mini}") String openAiModel
    ) {
        this.userRepository = userRepository;
        this.transactionRepository = transactionRepository;
        this.openAiKey = openAiKey;
        this.openAiModel = openAiModel;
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

        String deterministicSummary = String.format(
                "Based on your authorized records for %s (%s): total income is %s %s and total expenses are %s %s (net %s %s across %d transactions).",
                period,
                includeWorkspace ? "Personal + Shared Workspace" : "Personal only",
                MoneyUtils.fromMinorUnits(income), user.getDefaultCurrency(),
                MoneyUtils.fromMinorUnits(expense), user.getDefaultCurrency(),
                MoneyUtils.fromMinorUnits(income - expense), user.getDefaultCurrency(),
                authorized.size()
        );

        String reply = deterministicSummary;
        if (openAiKey != null && !openAiKey.isBlank()) {
            try {
                RestClient client = RestClient.create("https://api.openai.com/v1");
                Map<?, ?> response = client.post()
                        .uri("/chat/completions")
                        .header("Authorization", "Bearer " + openAiKey)
                        .body(Map.of(
                                "model", openAiModel,
                                "messages", List.of(
                                        Map.of("role", "system", "content",
                                                "You are PennyWise AI. Answer strictly from this authorized summary and never invent figures. Always state the source period: " + deterministicSummary),
                                        Map.of("role", "user", "content", request.prompt())
                                )
                        ))
                        .retrieve()
                        .body(Map.class);
                if (response != null && response.get("choices") instanceof List<?> choices && !choices.isEmpty()) {
                    Object first = choices.get(0);
                    if (first instanceof Map<?, ?> choice && choice.get("message") instanceof Map<?, ?> msg) {
                        Object content = msg.get("content");
                        if (content != null) {
                            reply = content.toString();
                        }
                    }
                }
            } catch (Exception ignored) {
                reply = deterministicSummary;
            }
        }

        return ResponseEntity.ok(Map.of(
                "reply", reply,
                "sourcePeriod", period,
                "scope", includeWorkspace ? "PERSONAL_AND_SHARED" : "PERSONAL_ONLY",
                "recordCount", authorized.size(),
                "suggestionOnly", true
        ));
    }
}
