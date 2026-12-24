package com.pennywise.planning;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "goal_contributions")
public class GoalContributionEntity {
    @Id
    private String id = UUID.randomUUID().toString();

    @Column(name = "goal_id", nullable = false)
    private String goalId;

    @Column(name = "contributor_user_id", nullable = false)
    private String contributorUserId;

    @Column(name = "amount_minor", nullable = false)
    private long amountMinor;

    private String note;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    public String getId() { return id; }
    public String getGoalId() { return goalId; }
    public void setGoalId(String goalId) { this.goalId = goalId; }
    public String getContributorUserId() { return contributorUserId; }
    public void setContributorUserId(String contributorUserId) { this.contributorUserId = contributorUserId; }
    public long getAmountMinor() { return amountMinor; }
    public void setAmountMinor(long amountMinor) { this.amountMinor = amountMinor; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
}
