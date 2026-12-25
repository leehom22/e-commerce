package com.ecommerce.shopee.auth.refreshToken;

import java.util.Optional;

import java.time.LocalDateTime;

import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken,Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM RefreshToken t JOIN FETCH t.userAccount WHERE t.tokenHash = :tokenHash")
    Optional<RefreshToken> findByTokenHashForUpdate(@Param("tokenHash") String tokenHash);

    @Modifying
    @Query("UPDATE RefreshToken t SET t.revokedAt = :revokedAt " +
            "WHERE t.userAccount.id = :userId AND t.revokedAt IS NULL")
    int revokeAllActiveByUserAccountId(
            @Param("userId") Long userId,
            @Param("revokedAt") LocalDateTime revokedAt);
}
