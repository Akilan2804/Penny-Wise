package com.pennywise.common;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AuditEventRepository extends JpaRepository<AuditEventEntity, String> {
    List<AuditEventEntity> findByWorkspaceIdOrderByCreatedAtDesc(String workspaceId);
    List<AuditEventEntity> findTop50ByOrderByCreatedAtDesc();
}
