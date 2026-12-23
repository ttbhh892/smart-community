package com.example.SmartCommunity.controller;

import com.example.SmartCommunity.annotation.AutoDispatch;
import com.example.SmartCommunity.service.DispatchService;
import com.example.SmartCommunity.service.VideoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.apache.commons.io.FilenameUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

@Tag(name = "视频接口")
@RestController
@RequestMapping("/Video")
public class VideoController {

    @Autowired
    private VideoService videoService;
    @Autowired
    private RestTemplate restTemplate;

    // 配置常量
    private static final String APP_ID = "2e09d4ee95e1407bba75a7e7c2378701";
    private static final String APP_KEY = "cb1913b1927f51af58d6a62480d278a9884d5c4ccafbbf361379bceddab9c730c3a8d56a0c3190d171d991444dd53069a038d61a4f8836cd7d0ee3e4302bf3a00ddaa77b716b63e2d12040deb2cb0eba70a43f6418c9c5f88600bb43c44d81190fc70a09c277aa5036135aab7a12a238adb1b3ed0fd235c7592cd08ab4542778ca34671d84a4048b91a018913ea772cd87e7fca316753c888fcf50eb181822c46a5ff38680a553f13a47854b7af401f855df999affca1434c2af3afacee314ed0a9988c88d4307341184af81bc9903c0d3644abcda8c4851aab4036d7a5c7a76b8db3519d18799f708cfc2881a639eae564bd87c438f88b885ed8240c6f4f5cc";
    private static final String BASE_URL = "https://t-shequ.21cn.com:18080";

    @Operation(summary = "获取当前节点状态")
    @GetMapping("/node/status")
    @AutoDispatch
    public ResponseEntity<?> getCurrentNodeStatus() {
        try {
            Map<String, Object> status = videoService.getCurrentNodeStatus();
            return ResponseEntity.ok(status);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * 获取视频回放地址
     *
     * @param videoRequest 包含 communityId 和 deviceId 的请求体
     * @return 视频回放地址信息
     */
    @Operation(summary = "获取视频回放地址")
    @PostMapping("/playback")
    public ResponseEntity<?> getVideoPlayback(@RequestBody VideoPlaybackRequest videoRequest) {
        try {
            // 1. 生成 token
            String accessToken = generateAccessToken();

            // 2. 使用 token 获取视频回放地址
            Map<String, Object> videoData = getVideoData(accessToken, videoRequest.getCommunityId(), videoRequest.getDeviceId());

            return ResponseEntity.ok(videoData);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * 生成访问令牌
     */
    private String generateAccessToken() throws Exception {
        try {
            // 生成时间戳
            String timestamp = String.valueOf(System.currentTimeMillis() / 1000);

            // 生成 sign
            String signRaw = APP_KEY + timestamp;
            MessageDigest md5 = MessageDigest.getInstance("MD5");
            byte[] signMd5 = md5.digest(signRaw.getBytes(StandardCharsets.UTF_8));
            String sign = Base64.getEncoder().encodeToString(signMd5);

            // 生成 app_secret
            String appSecretRaw = APP_KEY + sign;
            byte[] appSecretMd5 = md5.digest(appSecretRaw.getBytes(StandardCharsets.UTF_8));
            String appSecret = Base64.getEncoder().encodeToString(appSecretMd5);

            // 构建登录请求
            Map<String, String> loginPayload = new HashMap<>();
            loginPayload.put("app_id", APP_ID);
            loginPayload.put("app_secret", appSecret);
            loginPayload.put("sign", sign);
            loginPayload.put("timestamp", timestamp);

            String loginUrl = BASE_URL + "/data-gateway/login/getToken";

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, String>> request = new HttpEntity<>(loginPayload, headers);

            ResponseEntity<Map> response = restTemplate.postForEntity(loginUrl, request, Map.class);

            if (!response.getStatusCode().is2xxSuccessful()) {
                throw new Exception("登录请求失败: " + response.getStatusCode());
            }

            Map<String, Object> responseBody = response.getBody();
            if (responseBody == null || !responseBody.containsKey("data")) {
                throw new Exception("获取 token 失败: 响应格式错误");
            }

            Map<String, Object> data = (Map<String, Object>) responseBody.get("data");
            if (!data.containsKey("accesstoken")) {
                throw new Exception("获取 token 失败: 未返回 accesstoken");
            }

            return (String) data.get("accesstoken");

        } catch (NoSuchAlgorithmException e) {
            throw new Exception("MD5 算法不可用", e);
        }
    }

    /**
     * 获取视频数据
     */
    private Map<String, Object> getVideoData(String accessToken, String communityId, String deviceId) throws Exception {
        String videoUrl = BASE_URL + "/data-gateway/community/v1/video/query";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("accesstoken", accessToken);

        Map<String, String> videoPayload = new HashMap<>();
        videoPayload.put("communityId", communityId);
        videoPayload.put("deviceId", deviceId);

        HttpEntity<Map<String, String>> request = new HttpEntity<>(videoPayload, headers);

        ResponseEntity<Map> response = restTemplate.postForEntity(videoUrl, request, Map.class);

        if (!response.getStatusCode().is2xxSuccessful()) {
            throw new Exception("获取视频地址请求失败: " + response.getStatusCode());
        }

        Map<String, Object> responseBody = response.getBody();
        if (responseBody == null) {
            throw new Exception("获取视频地址失败: 响应为空");
        }

        return responseBody;
    }

    /**
     * 搜索相似视频
     */
    @Operation(summary = "搜索相似视频")
    @PostMapping("/search")
    @AutoDispatch
    public ResponseEntity<?> searchVideos(@RequestBody SearchRequest searchRequest) {
        try {
            List<Map<String, Object>> results = videoService.searchVideos(searchRequest.getText(), searchRequest.getK());

            // 构建基础 URL
            String baseUrl = ServletUriComponentsBuilder.fromCurrentContextPath().build().toUriString();

            // 为每个结果添加视频播放的 URL
            for (Map<String, Object> result : results) {
                String filename = (String) result.get("video");
                String videoUrl = baseUrl + "/Video/videos/" + filename;
                result.put("videoUrl", videoUrl);
            }

            return ResponseEntity.ok(Map.of("results", results));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * 上传视频并获取特征
     */
    @Operation(summary = "上传视频并获取特征")
    @PostMapping("/embed/video")
    @AutoDispatch
    public ResponseEntity<?> embedVideo(@RequestParam("video") MultipartFile videoFile) {
        try {
            List<Float> embedding = videoService.embedVideo(videoFile);
            return ResponseEntity.ok(Map.of("embedding", embedding));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * 输入文本并获取特征
     */
    @Operation(summary = "输入文本并获取特征")
    @PostMapping("/embed/text")
    @AutoDispatch
    public ResponseEntity<?> embedText(@RequestBody TextRequest textRequest) {
        try {
            List<Float> embedding = videoService.embedText(textRequest.getText());
            return ResponseEntity.ok(Map.of("embedding", embedding));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * 获取视频文件的二进制数据
     */
    @Operation(summary = "获取视频文件")
    @GetMapping("/videos/{filename:.+}")
    @AutoDispatch
    public ResponseEntity<byte[]> getVideo(@PathVariable String filename) {
        try {
            byte[] videoData = videoService.getVideoData(filename);

            // 根据文件扩展名确定 Content-Type
            String contentType = "application/octet-stream";
            String extension = FilenameUtils.getExtension(filename).toLowerCase();

            switch (extension) {
                case "mp4":
                    contentType = "video/mp4";
                    break;
                case "avi":
                    contentType = "video/x-msvideo";
                    break;
                case "mov":
                    contentType = "video/quicktime";
                    break;
                case "mkv":
                    contentType = "video/x-matroska";
                    break;
                case "flv":
                    contentType = "video/x-flv";
                    break;
                case "wmv":
                    contentType = "video/x-ms-wmv";
                    break;
                default:
                    break;
            }

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType(contentType));
            headers.setContentLength(videoData.length);
            headers.setContentDisposition(ContentDisposition.builder("inline").filename(filename).build());

            return new ResponseEntity<>(videoData, headers, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.NOT_FOUND);
        }
    }

    /**
     * 上传视频并将其转发到 Flask 进行处理
     */
    @Operation(summary = "上传视频并转发到 Flask")
    @PostMapping("/upload/video")
    public ResponseEntity<?> uploadVideo(@RequestParam("video") MultipartFile videoFile) {
        try {
            // 将 MultipartFile 转为字节数组
            byte[] videoBytes = videoFile.getBytes();

            // 将视频文件字节数据传递给 Flask 服务进行处理
            String flaskResponse = null;
            try {
                flaskResponse = videoService.sendVideoToFlask(videoBytes, videoFile.getOriginalFilename());
            } catch (Exception e) {
                e.printStackTrace();
            }

            // 返回结果
            return ResponseEntity.ok(Map.of("status", "success", "message", flaskResponse));
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * 定义用于视频回放请求的内部类
     */
    public static class VideoPlaybackRequest {
        private String communityId;
        private String deviceId;

        // Getters and Setters
        public String getCommunityId() {
            return communityId;
        }

        public void setCommunityId(String communityId) {
            this.communityId = communityId;
        }

        public String getDeviceId() {
            return deviceId;
        }

        public void setDeviceId(String deviceId) {
            this.deviceId = deviceId;
        }
    }

    /**
     * 定义用于搜索请求的内部类
     */
    public static class SearchRequest {
        private String text;
        private int k = 1; // 默认值为1

        public String getText() {
            return text;
        }

        public void setText(String text) {
            this.text = text;
        }

        public int getK() {
            return k;
        }

        public void setK(int k) {
            this.k = k;
        }
    }

    /**
     * 定义用于文本特征请求的内部类
     */
    public static class TextRequest {
        private String text;

        public String getText() {
            return text;
        }

        public void setText(String text) {
            this.text = text;
        }
    }
}