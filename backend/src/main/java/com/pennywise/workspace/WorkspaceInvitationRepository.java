package com.pennywise.workspace;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface WorkspaceInvitationRepository extends JpaRepository<WorkspaceInvitationEntity, String> {
    List<WorkspaceInvitationEntity> findByEmailIgnoreCaseAndStatus(String email, String status);
    List<WorkspaceInvitationEntity> findByWorkspaceIdAndStatus(String workspaceId, String status);
}
