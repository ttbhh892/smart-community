package com.example.SmartCommunity.controller;

import com.example.SmartCommunity.dto.PostbackDTO;
import com.example.SmartCommunity.service.PostbackService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "回传事件接口")
@RestController
@RequestMapping("/Postback")
public class PostbackController {

    @Autowired
    private PostbackService postbackService;

    @Operation(summary = "新增回传事件", description = "添加一条新的回传事件记录")
    @PostMapping("/create")
    public ResponseEntity<Map<String, Object>> create(@RequestBody PostbackDTO postbackDTO) {
        Map<String, Object> result = postbackService.createPostback(postbackDTO);
        return ResponseEntity.status((Integer) result.get("code")).body(result);
    }

    @Operation(summary = "获取全部回传事件", description = "查询所有回传事件列表")
    @GetMapping("/list")
    public ResponseEntity<Map<String, Object>> list() {
        Map<String, Object> result = postbackService.getAllPostbacks();
        return ResponseEntity.status((Integer) result.get("code")).body(result);
    }
}