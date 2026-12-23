package com.example.SmartCommunity.service;

import com.example.SmartCommunity.dto.PostbackDTO;

import java.util.Map;

public interface PostbackService {

    Map<String, Object> createPostback(PostbackDTO postbackDTO);

    Map<String, Object> getAllPostbacks();
}