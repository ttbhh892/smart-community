package com.example.SmartCommunity.repository;

import com.example.SmartCommunity.model.PointsLedger;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PointsLedgerRepository extends JpaRepository<PointsLedger, Long> {
    boolean existsByUserIDAndBizTypeAndBizID(Long userID, String bizType, Long bizID);
    Optional<PointsLedger> findByUserIDAndBizTypeAndBizID(Long userID, String bizType, Long bizID);
    List<PointsLedger> findAllByUserIDOrderByCreatedAtDesc(Long userID);
}
