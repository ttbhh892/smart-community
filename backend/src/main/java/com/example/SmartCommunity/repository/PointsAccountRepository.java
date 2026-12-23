package com.example.SmartCommunity.repository;

import com.example.SmartCommunity.model.PointsAccount;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PointsAccountRepository extends JpaRepository<PointsAccount, Long> {
    Optional<PointsAccount> findByUserID(Long userID);

    @Modifying
    @Query(value = """
            INSERT IGNORE INTO PointsAccount
                (UserID, AvailablePoints, CreatedAt, UpdatedAt, Version)
            VALUES (:userID, 0, CURRENT_TIMESTAMP(6), CURRENT_TIMESTAMP(6), 0)
            """, nativeQuery = true)
    void ensureAccountExists(@Param("userID") Long userID);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select account from PointsAccount account where account.userID = :userID")
    Optional<PointsAccount> findByUserIDForUpdate(@Param("userID") Long userID);
}
