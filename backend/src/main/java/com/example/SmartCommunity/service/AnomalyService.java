package com.example.SmartCommunity.service;

import com.example.SmartCommunity.dto.AnomalyDTO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

public interface AnomalyService {

    // 展示全部异常事件
    Map<String, Object> getAllAnomalies();

    // 新增一条异常事件
    Map<String, Object> addAnomaly(AnomalyDTO anomalyDTO, MultipartFile imageFile);

    // 编辑一条异常事件
    Map<String, Object> updateAnomaly(String eventId, AnomalyDTO anomalyDTO, MultipartFile imageFile);

    // 删除一条异常事件
    Map<String, Object> deleteAnomaly(String eventId);
}