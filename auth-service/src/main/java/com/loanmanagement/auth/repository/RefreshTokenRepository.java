package com.loanmanagement.auth.repository;

import com.loanmanagement.auth.entity.RefreshToken;
import com.loanmanagement.auth.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    Optional<RefreshToken> findByTokenHash(String tokenHash);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from RefreshToken r where r.tokenHash = :tokenHash")
    Optional<RefreshToken> findByTokenHashForUpdate(@Param("tokenHash") String tokenHash);
 
    @Modifying
    int deleteByExpiryDateBefore(LocalDateTime expiryDate);

    @Modifying
    void deleteByUser(User user);

    @Modifying
    @Query("update RefreshToken r set r.revoked = true "
            + "where r.user = :user and r.revoked = false")
    int revokeAllActiveForUser(@Param("user") User user);
}
