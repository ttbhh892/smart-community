package com.example.SmartCommunity.repository;

import com.example.SmartCommunity.model.RewardItem;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface RewardItemRepository extends JpaRepository<RewardItem, Long> {
    List<RewardItem> findAllByOrderByCreatedAtDesc();
    List<RewardItem> findAllByEnabledTrueOrderByCreatedAtDesc();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from RewardItem r where r.id = :id")
    Optional<RewardItem> findByIdForUpdate(Long id);
}
