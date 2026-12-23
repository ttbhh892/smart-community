package com.example.SmartCommunity.service.impl;

import com.example.SmartCommunity.dto.PostbackDTO;
import com.example.SmartCommunity.model.Postback;
import com.example.SmartCommunity.repository.PostbackRepository;
import com.example.SmartCommunity.service.PostbackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.apache.commons.lang3.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class PostbackServiceImpl implements PostbackService {

    @Autowired
    private PostbackRepository postbackRepository;

    @Override
    public Map<String, Object> createPostback(PostbackDTO postbackDTO) {
        Map<String, Object> response = new HashMap<>();

        if (postbackDTO == null) {
            response.put("code", HttpStatus.BAD_REQUEST.value());
            response.put("message", "请求数据不能为空");
            return response;
        }
        if (postbackDTO.getAck() == null) {
            response.put("code", HttpStatus.BAD_REQUEST.value());
            response.put("message", "ack 字段必须为布尔值，不能为空");
            return response;
        }
        if (StringUtils.isBlank(postbackDTO.getEventType())) {
            response.put("code", HttpStatus.BAD_REQUEST.value());
            response.put("message", "事件类型不能为空");
            return response;
        }
        if (StringUtils.isBlank(postbackDTO.getEventTimestamp())) {
            response.put("code", HttpStatus.BAD_REQUEST.value());
            response.put("message", "事件时间戳不能为空");
            return response;
        }
        if (StringUtils.isBlank(postbackDTO.getTaskId())) {
            response.put("code", HttpStatus.BAD_REQUEST.value());
            response.put("message", "任务编号不能为空");
            return response;
        }

        try {
            // 将 DTO 转换为实体（ack 已确保非空）
            Postback postback = new Postback();
            postback.setAck(postbackDTO.getAck());
            postback.setEventType(postbackDTO.getEventType());
            postback.setEventTimestamp(postbackDTO.getEventTimestamp());
            postback.setTaskId(postbackDTO.getTaskId());
            postback.setAudioUrl(postbackDTO.getAudioUrl());
            postback.setVideoUrl(postbackDTO.getVideoUrl());

            Postback saved = postbackRepository.save(postback);

            PostbackDTO resultDTO = new PostbackDTO(
                    saved.getAck(),
                    saved.getEventType(),
                    saved.getEventTimestamp(),
                    saved.getTaskId(),
                    saved.getAudioUrl(),
                    saved.getVideoUrl()
            );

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
    public Map<String, Object> getAllPostbacks() {
        Map<String, Object> response = new HashMap<>();

        try {
            List<Postback> postbacks = postbackRepository.findAll();

            List<PostbackDTO> dtoList = postbacks.stream()
                    .map(entity -> new PostbackDTO(
                            entity.getAck(),
                            entity.getEventType(),
                            entity.getEventTimestamp(),
                            entity.getTaskId(),
                            entity.getAudioUrl(),
                            entity.getVideoUrl()
                    ))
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
}