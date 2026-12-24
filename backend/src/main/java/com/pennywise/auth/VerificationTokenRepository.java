package com.pennywise.auth;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface VerificationTokenRepository extends JpaRepository<VerificationTokenEntity, String> {
    Optional<VerificationTokenEntity> findByTokenHashAndPurpose(String tokenHash, String purpose);
}
