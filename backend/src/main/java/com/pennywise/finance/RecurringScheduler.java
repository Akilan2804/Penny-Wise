package com.pennywise.finance;

import com.pennywise.notification.NotificationEntity;
import com.pennywise.notification.NotificationRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;

@Component
public class RecurringScheduler {

    private final RecurringRuleRepository ruleRepository;
    private final TransactionRepository transactionRepository;
    private final NotificationRepository notificationRepository;

    public RecurringScheduler(
            RecurringRuleRepository ruleRepository,
            TransactionRepository transactionRepository,
            NotificationRepository notificationRepository
    ) {
        this.ruleRepository = ruleRepository;
        this.transactionRepository = transactionRepository;
        this.notificationRepository = notificationRepository;
    }

    @Scheduled(cron = "0 0 * * * *")
    @Transactional
    public void processDueRules() {
        LocalDate today = LocalDate.now();
        for (RecurringRuleEntity rule : ruleRepository.findByActiveTrueAndNextRunAtLessThanEqual(today)) {
            TransactionEntity tx = new TransactionEntity();
            tx.setOwnerUserId(rule.getOwnerUserId());
            tx.setCategoryId(rule.getCategoryId());
            tx.setType(rule.getType());
            tx.setAmountMinor(rule.getAmountMinor());
            tx.setCurrency(rule.getCurrency());
            tx.setTitle(rule.getTitle() + " (Recurring)");
            tx.setOccurredAt(Instant.now());
            tx.setVisibility("PRIVATE");
            transactionRepository.save(tx);

            NotificationEntity notif = new NotificationEntity();
            notif.setUserId(rule.getOwnerUserId());
            notif.setType("RECURRING_POSTED");
            notif.setTitle("Recurring transaction posted");
            notif.setBody(rule.getTitle() + " was automatically recorded.");
            notificationRepository.save(notif);

            LocalDate next = switch (rule.getFrequency()) {
                case "WEEKLY" -> rule.getNextRunAt().plusWeeks(1);
                case "YEARLY" -> rule.getNextRunAt().plusYears(1);
                default -> rule.getNextRunAt().plusMonths(1);
            };
            rule.setNextRunAt(next);
            ruleRepository.save(rule);
        }
    }
}
