package com.pennywise.finance;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface CategoryRepository extends JpaRepository<CategoryEntity, String> {
    @Query("SELECT c FROM CategoryEntity c WHERE c.isSystem = true OR c.userId = :userId ORDER BY c.isSystem DESC, c.name ASC")
    List<CategoryEntity> findAvailableForUser(String userId);
}
