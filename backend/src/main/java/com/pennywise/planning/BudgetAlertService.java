package com.pennywise.planning;

import com.pennywise.finance.TransactionEntity;
import com.pennywise.finance.TransactionRepository;
import com.pennywise.notification.NotificationEntity;
import com.pennywise.notification.NotificationRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BudgetAlertService {

    private final BudgetRepository budgetRepository;
    private final TransactionRepository transactionRepository;
    private final NotificationRepository notificationRepository;

    public BudgetAlertService(
            BudgetRepository budgetRepository,
            TransactionRepository transactionRepository,
            NotificationRepository notificationRepository
    ) {
        this.budgetRepository = budgetRepository;
        this.transactionRepository = transactionRepository;
        this.notificationRepository = notificationRepository;
    }

    public void checkAlertsForUser(String userId) {
        List<TransactionEntity> txs = transactionRepository.findVisibleToUser(userId);
        for (BudgetEntity b : budgetRepository.findVisibleToUser(userId)) {
            if (!b.getOwnerUserId().equals(userId) || b.getLimitMinor() <= 0) continue;
            long spent = txs.stream()
                    .filter(t -> "EXPENSE".equals(t.getType()))
                    .filter(t -> b.getCategoryId() == null || b.getCategoryId().equals(t.getCategoryId()))
                    .mapToLong(TransactionEntity::getAmountMinor)
                    .sum();
            int pct = (int) ((spent * 100) / b.getLimitMinor());
            if (pct >= 100) {
                createNotification(userId, "BUDGET_EXCEEDED", "Budget exceeded: " + b.getName(),
                        "You have reached " + pct + "% of your " + b.getName() + " budget.");
            } else if (pct >= b.getAlertThresholdPct()) {
                createNotification(userId, "BUDGET_THRESHOLD", "Budget alert: " + b.getName(),
                        "You have used " + pct + "% of your " + b.getName() + " budget.");
            }
        }
    }

    private void createNotification(String userId, String type, String title, String body) {
        NotificationEntity n = new NotificationEntity();
        n.setUserId(userId);
        n.setType(type);
        n.setTitle(title);
        n.setBody(body);
        notificationRepository.save(n);
    }
}
