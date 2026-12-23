package com.example.SmartCommunity.repository;

import com.example.SmartCommunity.model.MutualAidTask;
import com.example.SmartCommunity.model.MutualAidTaskStatus;
import java.util.List;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MutualAidTaskRepository extends JpaRepository<MutualAidTask, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select task from MutualAidTask task where task.id = :id")
    Optional<MutualAidTask> findByIdForUpdate(@Param("id") Long id);

    List<MutualAidTask> findAllByStatusOrderByCreatedAtDesc(MutualAidTaskStatus status);
    List<MutualAidTask> findAllByPublisherIDOrderByCreatedAtDesc(Long publisherID);
    List<MutualAidTask> findAllByOrderByCreatedAtDesc();
}
