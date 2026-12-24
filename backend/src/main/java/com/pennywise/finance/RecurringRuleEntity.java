package com.pennywise.finance;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "recurring_rules")
public class RecurringRuleEntity {
    @Id
    private String id = UUID.randomUUID().toString();

    @Column(name = "owner_user_id", nullable = false)
    private String ownerUserId;

    @Column(name = "category_id")
    private String categoryId;

    @Column(nullable = false)
    private String type;

    @Column(name = "amount_minor", nullable = false)
    private long amountMinor;

    @Column(nullable = false)
    private String currency = "USD";

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String frequency = "MONTHLY"; // WEEKLY, MONTHLY, YEARLY

    @Column(name = "next_run_at", nullable = false)
    private LocalDate nextRunAt = LocalDate.now().plusMonths(1);

    @Column(nullable = false)
    private boolean active = true;

    public String getId() { return id; }
    public String getOwnerUserId() { return ownerUserId; }
    public void setOwnerUserId(String ownerUserId) { this.ownerUserId = ownerUserId; }
    public String getCategoryId() { return categoryId; }
    public void setCategoryId(String categoryId) { this.categoryId = categoryId; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public long getAmountMinor() { return amountMinor; }
    public void setAmountMinor(long amountMinor) { this.amountMinor = amountMinor; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getFrequency() { return frequency; }
    public void setFrequency(String frequency) { this.frequency = frequency; }
    public LocalDate getNextRunAt() { return nextRunAt; }
    public void setNextRunAt(LocalDate nextRunAt) { this.nextRunAt = nextRunAt; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
