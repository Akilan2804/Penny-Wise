package com.pennywise.finance;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface TransactionRepository extends JpaRepository<TransactionEntity, String> {
    @Query("""
        SELECT t FROM TransactionEntity t
        WHERE t.deleted = false
          AND (
            t.ownerUserId = :userId
            OR (t.visibility = 'SHARED' AND t.workspaceId IN (
                SELECT wm.workspaceId FROM WorkspaceMemberEntity wm WHERE wm.userId = :userId
            ))
          )
        ORDER BY t.occurredAt DESC
    """)
    List<TransactionEntity> findVisibleToUser(String userId);

    @Query("""
        SELECT t FROM TransactionEntity t
        WHERE t.ownerUserId = :userId
        ORDER BY t.occurredAt DESC
    """)
    List<TransactionEntity> findAllOwnedByUser(String userId);

    Optional<TransactionEntity> findByIdAndOwnerUserId(String id, String ownerUserId);
}
