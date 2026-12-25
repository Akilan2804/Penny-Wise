package com.pennywise.finance;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AttachmentRepository extends JpaRepository<AttachmentEntity, String> {
    List<AttachmentEntity> findByTransactionIdOrderByCreatedAtDesc(String transactionId);
}
