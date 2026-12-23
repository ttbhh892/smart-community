package com.example.SmartCommunity.repository;

import com.example.SmartCommunity.model.RewardRedemption;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RewardRedemptionRepository extends JpaRepository<RewardRedemption, Long> {
    Optional<RewardRedemption> findByUserIDAndRequestID(Long userID, String requestID);

    List<RewardRedemption> findAllByUserIDOrderByCreatedAtDesc(Long userID);
    List<RewardRedemption> findAllByOrderByCreatedAtDesc();
}
