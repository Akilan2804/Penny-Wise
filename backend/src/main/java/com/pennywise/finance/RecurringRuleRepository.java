package com.pennywise.finance;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RecurringRuleRepository extends JpaRepository<RecurringRuleEntity, String> {
    List<RecurringRuleEntity> findByOwnerUserIdAndActiveTrueOrderByNextRunAtAsc(String ownerUserId);
}
