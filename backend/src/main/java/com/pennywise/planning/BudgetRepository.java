package com.pennywise.planning;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface BudgetRepository extends JpaRepository<BudgetEntity, String> {
    @Query("""
        SELECT b FROM BudgetEntity b
        WHERE b.ownerUserId = :userId
           OR (b.visibility = 'SHARED' AND b.workspaceId IN (
               SELECT wm.workspaceId FROM WorkspaceMemberEntity wm WHERE wm.userId = :userId
           ))
        ORDER BY b.createdAt DESC
    """)
    List<BudgetEntity> findVisibleToUser(String userId);
}
