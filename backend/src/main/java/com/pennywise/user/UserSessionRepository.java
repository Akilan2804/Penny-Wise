package com.pennywise.user;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface UserSessionRepository extends JpaRepository<UserSessionEntity, String> {
    List<UserSessionEntity> findByUserIdAndRevokedFalseOrderByLastUsedAtDesc(String userId);
    Optional<UserSessionEntity> findByRefreshTokenHash(String refreshTokenHash);
    List<UserSessionEntity> findByUserId(String userId);
}
