package com.example.SmartCommunity.repository;

import com.example.SmartCommunity.model.Anomaly;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AnomalyRepository extends JpaRepository<Anomaly, String> {
    // JpaRepository<实体类型, 主键类型>
    // 主键类型是 String，所以 existsById(String id) 接受 String 参数
}