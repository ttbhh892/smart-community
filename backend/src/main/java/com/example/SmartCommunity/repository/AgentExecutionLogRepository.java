package com.example.SmartCommunity.repository;

import com.example.SmartCommunity.model.AgentExecutionLog;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AgentExecutionLogRepository extends JpaRepository<AgentExecutionLog, Long> {
    List<AgentExecutionLog> findTop50ByUserIDOrderByCreatedAtDesc(Long userID);
    List<AgentExecutionLog> findTop100ByOrderByCreatedAtDesc();
}
