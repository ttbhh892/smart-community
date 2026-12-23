package com.example.SmartCommunity.service.impl;

import com.example.SmartCommunity.dto.AnomalyDTO;
import com.example.SmartCommunity.model.Anomaly;
import com.example.SmartCommunity.repository.AnomalyRepository;
import com.example.SmartCommunity.service.AnomalyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AnomalyServiceImpl implements AnomalyService {

    @Autowired
    private AnomalyRepository anomalyRepository;

    @Override
    public Map<String, Object> getAllAnomalies() {
        Map<String, Object> response = new HashMap<>();

        try {
            List<Anomaly> anomalies = anomalyRepository.findAll();

            List<AnomalyDTO> dtoList = anomalies.stream()
                    .map(entity -> {
                        AnomalyDTO dto = new AnomalyDTO();
                        dto.setEventId(entity.getEventId());
                        dto.setEventType(entity.getEventType());
                        dto.setProcessStatus(entity.getProcessStatus());
                        dto.setEventTimestamp(entity.getEventTimestamp());
                        // 图片转 Base64 返回给前端
                        if (entity.getImageData() != null && entity.getImageData().length > 0) {
                            dto.setImageData(java.util.Base64.getEncoder().encodeToString(entity.getImageData()));
                        }
                        dto.setEventAnalysis(entity.getEventAnalysis());
                        dto.setEventBackground(entity.getEventBackground());
                        return dto;
                    })
                    .collect(Collectors.toList());

            response.put("code", HttpStatus.OK.value());
            response.put("message", "查询成功");
            response.put("data", dtoList);
            return response;

        } catch (DataAccessException e) {
            response.put("code", HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.put("message", "数据库查询失败，请稍后再试");
            return response;
        } catch (Exception e) {
            response.put("code", HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.put("message", "发生未知错误，请稍后再试");
            return response;
        }
    }

    @Override
    public Map<String, Object> addAnomaly(AnomalyDTO anomalyDTO, MultipartFile imageFile) {
        Map<String, Object> response = new HashMap<>();

        // 参数校验
        if (anomalyDTO == null) {
            response.put("code", HttpStatus.BAD_REQUEST.value());
            response.put("message", "请求数据不能为空");
            return response;
        }
        if (StringUtils.isBlank(anomalyDTO.getEventId())) {
            response.put("code", HttpStatus.BAD_REQUEST.value());
            response.put("message", "事件编号不能为空");
            return response;
        }
        if (StringUtils.isBlank(anomalyDTO.getEventType())) {
            response.put("code", HttpStatus.BAD_REQUEST.value());
            response.put("message", "事件类型不能为空");
            return response;
        }
        if (anomalyDTO.getProcessStatus() == null) {
            response.put("code", HttpStatus.BAD_REQUEST.value());
            response.put("message", "处理状态不能为空");
            return response;
        }
        if (StringUtils.isBlank(anomalyDTO.getEventTimestamp())) {
            response.put("code", HttpStatus.BAD_REQUEST.value());
            response.put("message", "时间戳不能为空");
            return response;
        }

        // 检查编号是否已存在
        try {
            if (anomalyRepository.existsById(anomalyDTO.getEventId())) {
                response.put("code", HttpStatus.BAD_REQUEST.value());
                response.put("message", "事件编号已存在");
                return response;
            }
        } catch (DataAccessException e) {
            response.put("code", HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.put("message", "数据库操作失败，请稍后再试");
            return response;
        }

        try {
            Anomaly anomaly = new Anomaly();
            anomaly.setEventId(anomalyDTO.getEventId());
            anomaly.setEventType(anomalyDTO.getEventType());
            anomaly.setProcessStatus(anomalyDTO.getProcessStatus());
            anomaly.setEventTimestamp(anomalyDTO.getEventTimestamp());
            anomaly.setEventAnalysis(anomalyDTO.getEventAnalysis());
            anomaly.setEventBackground(anomalyDTO.getEventBackground());

            // 处理图片上传
            if (imageFile != null && !imageFile.isEmpty()) {
                try {
                    anomaly.setImageData(imageFile.getBytes());
                } catch (IOException e) {
                    response.put("code", HttpStatus.BAD_REQUEST.value());
                    response.put("message", "图片读取失败，请重新上传");
                    return response;
                }
            }

            Anomaly saved = anomalyRepository.save(anomaly);

            AnomalyDTO resultDTO = new AnomalyDTO();
            resultDTO.setEventId(saved.getEventId());
            resultDTO.setEventType(saved.getEventType());
            resultDTO.setProcessStatus(saved.getProcessStatus());
            resultDTO.setEventTimestamp(saved.getEventTimestamp());
            if (saved.getImageData() != null && saved.getImageData().length > 0) {
                resultDTO.setImageData(java.util.Base64.getEncoder().encodeToString(saved.getImageData()));
            }
            resultDTO.setEventAnalysis(saved.getEventAnalysis());
            resultDTO.setEventBackground(saved.getEventBackground());

            response.put("code", HttpStatus.OK.value());
            response.put("message", "新增成功");
            response.put("data", resultDTO);
            return response;

        } catch (DataAccessException e) {
            response.put("code", HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.put("message", "数据库操作失败，请稍后再试");
            return response;
        } catch (Exception e) {
            response.put("code", HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.put("message", "发生未知错误，请稍后再试");
            return response;
        }
    }

    @Override
    public Map<String, Object> updateAnomaly(String eventId, AnomalyDTO anomalyDTO, MultipartFile imageFile) {
        Map<String, Object> response = new HashMap<>();

        // 参数校验
        if (anomalyDTO == null) {
            response.put("code", HttpStatus.BAD_REQUEST.value());
            response.put("message", "请求数据不能为空");
            return response;
        }
        if (StringUtils.isBlank(eventId)) {
            response.put("code", HttpStatus.BAD_REQUEST.value());
            response.put("message", "事件编号不能为空");
            return response;
        }
        if (StringUtils.isBlank(anomalyDTO.getEventType())) {
            response.put("code", HttpStatus.BAD_REQUEST.value());
            response.put("message", "事件类型不能为空");
            return response;
        }
        if (anomalyDTO.getProcessStatus() == null) {
            response.put("code", HttpStatus.BAD_REQUEST.value());
            response.put("message", "处理状态不能为空");
            return response;
        }
        if (StringUtils.isBlank(anomalyDTO.getEventTimestamp())) {
            response.put("code", HttpStatus.BAD_REQUEST.value());
            response.put("message", "时间戳不能为空");
            return response;
        }

        try {
            // 检查要编辑的事件是否存在
            Anomaly existingAnomaly = anomalyRepository.findById(eventId).orElse(null);
            if (existingAnomaly == null) {
                response.put("code", HttpStatus.NOT_FOUND.value());
                response.put("message", "事件不存在");
                return response;
            }

            // 更新字段
            existingAnomaly.setEventType(anomalyDTO.getEventType());
            existingAnomaly.setProcessStatus(anomalyDTO.getProcessStatus());
            existingAnomaly.setEventTimestamp(anomalyDTO.getEventTimestamp());
            existingAnomaly.setEventAnalysis(anomalyDTO.getEventAnalysis());
            existingAnomaly.setEventBackground(anomalyDTO.getEventBackground());

            // 处理图片更新
            if (imageFile != null && !imageFile.isEmpty()) {
                try {
                    existingAnomaly.setImageData(imageFile.getBytes());
                } catch (IOException e) {
                    response.put("code", HttpStatus.BAD_REQUEST.value());
                    response.put("message", "图片读取失败，请重新上传");
                    return response;
                }
            } else {
                // 如果前端传了空的 imageData，表示要删除图片
                if (anomalyDTO.getImageData() == null || anomalyDTO.getImageData().isEmpty()) {
                    existingAnomaly.setImageData(null);
                }
                // 否则保留原图片
            }

            Anomaly updated = anomalyRepository.save(existingAnomaly);

            AnomalyDTO resultDTO = new AnomalyDTO();
            resultDTO.setEventId(updated.getEventId());
            resultDTO.setEventType(updated.getEventType());
            resultDTO.setProcessStatus(updated.getProcessStatus());
            resultDTO.setEventTimestamp(updated.getEventTimestamp());
            if (updated.getImageData() != null && updated.getImageData().length > 0) {
                resultDTO.setImageData(java.util.Base64.getEncoder().encodeToString(updated.getImageData()));
            }
            resultDTO.setEventAnalysis(updated.getEventAnalysis());
            resultDTO.setEventBackground(updated.getEventBackground());

            response.put("code", HttpStatus.OK.value());
            response.put("message", "更新成功");
            response.put("data", resultDTO);
            return response;

        } catch (DataAccessException e) {
            response.put("code", HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.put("message", "数据库操作失败，请稍后再试");
            return response;
        } catch (Exception e) {
            response.put("code", HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.put("message", "发生未知错误，请稍后再试");
            return response;
        }
    }

    @Override
    public Map<String, Object> deleteAnomaly(String eventId) {
        Map<String, Object> response = new HashMap<>();

        if (StringUtils.isBlank(eventId)) {
            response.put("code", HttpStatus.BAD_REQUEST.value());
            response.put("message", "事件编号不能为空");
            return response;
        }

        try {
            // 检查是否存在
            if (!anomalyRepository.existsById(eventId)) {
                response.put("code", HttpStatus.NOT_FOUND.value());
                response.put("message", "事件不存在");
                return response;
            }

            anomalyRepository.deleteById(eventId);

            response.put("code", HttpStatus.OK.value());
            response.put("message", "删除成功");
            return response;

        } catch (DataAccessException e) {
            response.put("code", HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.put("message", "数据库操作失败，请稍后再试");
            return response;
        } catch (Exception e) {
            response.put("code", HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.put("message", "发生未知错误，请稍后再试");
            return response;
        }
    }
}