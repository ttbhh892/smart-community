package com.example.SmartCommunity.controller;

import com.example.SmartCommunity.dto.DecisionDataDTO;
import com.example.SmartCommunity.dto.DecisionRequest;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/decision")
public class DecisionController {
    private final RestTemplate restTemplate = new RestTemplate();
    @PostMapping("/generate")
    public ResponseEntity<String> proxy(@RequestBody DecisionRequest request) {
        // 提取四个字段对象（冗余已忽略）
        DecisionDataDTO cleanData = request.getDecisionData();

        // 构造与 FastAPI 一致的结构
        Map<String, Object> body = new HashMap<>();
        body.put("decisionData", cleanData);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

        // 转发到内网 FastAPI（端口 8123）
        String fastApiUrl = "http://127.0.0.1:8123/generate-decision";
        ResponseEntity<String> response = restTemplate.postForEntity(fastApiUrl, entity, String.class);

        return ResponseEntity.status(response.getStatusCode()).body(response.getBody());
    }
}
