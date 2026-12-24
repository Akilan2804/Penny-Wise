package com.pennywise.planning;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "budgets")
public class BudgetEntity {
    @Id
    private String id = UUID.randomUUID().toString();

    @Column(name = "owner_user_id", nullable = false)
    private String ownerUserId;

    @Column(name = "workspace_id")
    private String workspaceId;

    @Column(name = "category_id")
    private String categoryId;

    @Column(nullable = false)
    private String name;

    @Column(name = "limit_minor", nullable = false)
    private long limitMinor;

    @Column(nullable = false)
    private String currency = "USD";

    @Column(name = "period_type", nullable = false)
    private String periodType = "MONTHLY";

    @Column(name = "alert_threshold_pct", nullable = false)
    private int alertThresholdPct = 80;

    @Column(nullable = false)
    private String visibility = "PRIVATE";

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    public String getId() { return id; }
    public String getOwnerUserId() { return ownerUserId; }
    public void setOwnerUserId(String ownerUserId) { this.ownerUserId = ownerUserId; }
    public String getWorkspaceId() { return workspaceId; }
    public void setWorkspaceId(String workspaceId) { this.workspaceId = workspaceId; }
    public String getCategoryId() { return categoryId; }
    public void setCategoryId(String categoryId) { this.categoryId = categoryId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public long getLimitMinor() { return limitMinor; }
    public void setLimitMinor(long limitMinor) { this.limitMinor = limitMinor; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    public String getPeriodType() { return periodType; }
    public void setPeriodType(String periodType) { this.periodType = periodType; }
    public int getAlertThresholdPct() { return alertThresholdPct; }
    public void setAlertThresholdPct(int alertThresholdPct) { this.alertThresholdPct = alertThresholdPct; }
    public String getVisibility() { return visibility; }
    public void setVisibility(String visibility) { this.visibility = visibility; }
}
