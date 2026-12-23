package com.example.SmartCommunity.repository;

import com.example.SmartCommunity.model.RepairIssueStatusLog;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RepairIssueStatusLogRepository extends JpaRepository<RepairIssueStatusLog, Long> {
    boolean existsByRepairIssueID(Long repairIssueID);

    List<RepairIssueStatusLog> findAllByRepairIssueIDOrderByCreatedAtAsc(Long repairIssueID);
}
