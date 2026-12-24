package com.pennywise.planning;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface GoalRepository extends JpaRepository<GoalEntity, String> {
    @Query("""
        SELECT g FROM GoalEntity g
        WHERE g.ownerUserId = :userId
           OR (g.visibility = 'SHARED' AND g.workspaceId IN (
               SELECT wm.workspaceId FROM WorkspaceMemberEntity wm WHERE wm.userId = :userId
           ))
        ORDER BY g.createdAt DESC
    """)
    List<GoalEntity> findVisibleToUser(String userId);
}
