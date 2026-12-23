package com.example.SmartCommunity.repository;

import com.example.SmartCommunity.model.RepairIssue;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RepairIssueRepository extends JpaRepository<RepairIssue, Integer> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select issue from RepairIssue issue where issue.id = :id")
    Optional<RepairIssue> findByIdForUpdate(@Param("id") Integer id);

    List<RepairIssue> findAllByResidentID(Long residentId);

    @Query("SELECT r.repairAddress FROM RepairIssue r")
    List<String> findAllRepairAddress();
}
