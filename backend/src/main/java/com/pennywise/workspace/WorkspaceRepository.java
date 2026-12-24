package com.pennywise.workspace;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface WorkspaceRepository extends JpaRepository<WorkspaceEntity, String> {
    @Query("SELECT w FROM WorkspaceEntity w WHERE w.id IN (SELECT wm.workspaceId FROM WorkspaceMemberEntity wm WHERE wm.userId = :userId)")
    List<WorkspaceEntity> findForUser(String userId);
}
