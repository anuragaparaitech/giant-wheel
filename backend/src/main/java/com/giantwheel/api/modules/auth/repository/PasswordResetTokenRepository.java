package com.giantwheel.api.modules.auth.repository;

import com.giantwheel.api.modules.auth.entity.PasswordResetToken;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;

@Repository
public interface PasswordResetTokenRepository
        extends JpaRepository<PasswordResetToken, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<PasswordResetToken> findByTokenHashAndConsumedAtIsNull(String tokenHash);

    @Modifying
    @Query("""
            UPDATE PasswordResetToken t
            SET t.consumedAt = :now
            WHERE t.user.id = :userId
            AND t.consumedAt IS NULL
            """)
    int invalidateAllByUserId(
            @Param("userId") Long userId,
            @Param("now") Instant now);

    @Query("""
            SELECT t.user.email
            FROM PasswordResetToken t
            WHERE t.tokenHash = :tokenHash
            AND t.consumedAt IS NULL
            """)
    Optional<String> findEmailByActiveTokenHash(
            @Param("tokenHash") String tokenHash);
}