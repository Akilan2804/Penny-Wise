package com.pennywise.finance;

import com.pennywise.common.MoneyUtils;
import com.pennywise.user.UserEntity;
import com.pennywise.user.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/insights")
public class InsightsController {

    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;

    public InsightsController(TransactionRepository transactionRepository, UserRepository userRepository) {
        this.transactionRepository = transactionRepository;
        this.userRepository = userRepository;
    }

    @GetMapping("/summary")
    public ResponseEntity<Map<String, Object>> summary(Authentication auth) {
        List<TransactionEntity> txs = transactionRepository.findVisibleToUser(auth.getName());
        String currency = userRepository.findById(auth.getName())
                .map(UserEntity::getDefaultCurrency)
                .orElse("USD");
        long income = txs.stream().filter(t -> "INCOME".equals(t.getType())).mapToLong(TransactionEntity::getAmountMinor).sum();
        long expense = txs.stream().filter(t -> "EXPENSE".equals(t.getType())).mapToLong(TransactionEntity::getAmountMinor).sum();
        long shared = txs.stream().filter(t -> "SHARED".equals(t.getVisibility()) && "EXPENSE".equals(t.getType())).mapToLong(TransactionEntity::getAmountMinor).sum();

        return ResponseEntity.ok(Map.of(
                "totalIncome", MoneyUtils.fromMinorUnits(income),
                "totalExpense", MoneyUtils.fromMinorUnits(expense),
                "netCashflow", MoneyUtils.fromMinorUnits(income - expense),
                "sharedExpense", MoneyUtils.fromMinorUnits(shared),
                "transactionCount", txs.size(),
                "currency", currency
        ));
    }

    @GetMapping("/trends")
    public ResponseEntity<List<Map<String, Object>>> trends(Authentication auth) {
        List<TransactionEntity> txs = transactionRepository.findVisibleToUser(auth.getName());
        Map<String, long[]> byMonth = new java.util.TreeMap<>();
        for (TransactionEntity t : txs) {
            String month = t.getOccurredAt().toString().substring(0, 7);
            long[] totals = byMonth.computeIfAbsent(month, k -> new long[2]);
            if ("INCOME".equals(t.getType())) totals[0] += t.getAmountMinor();
            if ("EXPENSE".equals(t.getType())) totals[1] += t.getAmountMinor();
        }
        List<Map<String, Object>> result = byMonth.entrySet().stream()
                .map(e -> Map.<String, Object>of(
                        "month", e.getKey(),
                        "income", MoneyUtils.fromMinorUnits(e.getValue()[0]),
                        "expense", MoneyUtils.fromMinorUnits(e.getValue()[1]),
                        "net", MoneyUtils.fromMinorUnits(e.getValue()[0] - e.getValue()[1])
                ))
                .toList();
        return ResponseEntity.ok(result);
    }

    @GetMapping("/categories")
    public ResponseEntity<List<Map<String, Object>>> byCategory(Authentication auth) {
        List<TransactionEntity> txs = transactionRepository.findVisibleToUser(auth.getName());
        Map<String, Long> totals = new java.util.LinkedHashMap<>();
        for (TransactionEntity t : txs) {
            if (!"EXPENSE".equals(t.getType())) continue;
            String key = t.getCategoryId() != null ? t.getCategoryId() : "Uncategorized";
            totals.merge(key, t.getAmountMinor(), Long::sum);
        }
        List<Map<String, Object>> result = totals.entrySet().stream()
                .map(e -> Map.<String, Object>of(
                        "category", e.getKey(),
                        "amount", MoneyUtils.fromMinorUnits(e.getValue()),
                        "amountMinor", e.getValue()
                ))
                .toList();
        return ResponseEntity.ok(result);
    }
}
