package com.pennywise.planning;

import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "goals")
public class GoalEntity {
    @Id
    private String id = UUID.randomUUID().toString();

    @Column(name = "owner_user_id", nullable = false)
    private String ownerUserId;

    @Column(name = "workspace_id")
    private String workspaceId;

    @Column(nullable = false)
    private String name;

    @Column(name = "target_minor", nullable = false)
    private long targetMinor;

    @Column(name = "current_minor", nullable = false)
    private long currentMinor = 0;

    @Column(nullable = false)
    private String currency = "USD";

    @Column(name = "target_date")
    private LocalDate targetDate;

    @Column(nullable = false)
    private String visibility = "PRIVATE";

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    public String getId() { return id; }
    public String getOwnerUserId() { return ownerUserId; }
    public void setOwnerUserId(String ownerUserId) { this.ownerUserId = ownerUserId; }
    public String getWorkspaceId() { return workspaceId; }
    public void setWorkspaceId(String workspaceId) { this.workspaceId = workspaceId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public long getTargetMinor() { return targetMinor; }
    public void setTargetMinor(long targetMinor) { this.targetMinor = targetMinor; }
    public long getCurrentMinor() { return currentMinor; }
    public void setCurrentMinor(long currentMinor) { this.currentMinor = currentMinor; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    public LocalDate getTargetDate() { return targetDate; }
    public void setTargetDate(LocalDate targetDate) { this.targetDate = targetDate; }
    public String getVisibility() { return visibility; }
    public void setVisibility(String visibility) { this.visibility = visibility; }
}
