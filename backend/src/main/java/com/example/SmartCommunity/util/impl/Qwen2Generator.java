package com.example.SmartCommunity.util.impl;

import com.example.SmartCommunity.dto.ChatMessageDTO;
import com.example.SmartCommunity.service.DispatchService;
import com.example.SmartCommunity.util.AiResponseGenerator;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.regex.Pattern;
import java.util.regex.Matcher;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

@Component
public class Qwen2Generator implements AiResponseGenerator {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private DispatchService dispatchService;  // 如果你后续需要调度服务，取消注释即可

    // MiniMax API 配置
    @Value("${minimax.api.key}")
    private String miniMaxApiKey;

    @Value("${minimax.api.url:https://api.minimaxi.com/v1/chat/completions}")
    private String miniMaxApiUrl;

    @Value("${minimax.api.model:MiniMax-M3}")
    private String miniMaxModel;

    @Value("${agent.api.url:https://openrouter.ai/api/v1/chat/completions}")
    private String agentApiUrl;

    @Value("${agent.api.key:}")
    private String agentApiKey;

    @Value("${agent.api.model:openrouter/free}")
    private String agentApiModel;

    @Value("${agent.model.local.url:http://localhost:2676/v1/chat/completions}")
    private String localModelUrl;

    @Value("${agent.model.local.name:Qwen2.5-VL-3B-Instruct}")
    private String localModelName;

    @Value("${agent.model.connect-timeout-ms:3000}")
    private int connectTimeoutMs;

    @Value("${agent.model.read-timeout-ms:30000}")
    private int readTimeoutMs;

    @Override
    public ChatMessageDTO generateResponse(ChatMessageDTO message) throws Exception {
        Exception configuredApiError = null;
        if (agentApiKey != null && !agentApiKey.isBlank()) {
            try {
                return generateResponseFromOpenAiCompatibleApi(message);
            } catch (Exception error) {
                configuredApiError = error;
                System.err.println("Configured Agent API failed, fallback to local model. Error: "
                        + error.getMessage());
            }
        }
        try {
            // 原逻辑：调用本地 Qwen 模型
            // BestNodeInfo info = dispatchService.searchChatUrl();
            // URL url = new URL(info.getIp() + "/v1/chat/completions");
            URL url = new URL(localModelUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            configureTimeouts(connection);
            connection.setRequestMethod("POST");
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setDoOutput(true);

            String requestBody = buildRequestBody(message, localModelName, false);
            try (OutputStream os = connection.getOutputStream()) {
                byte[] input = requestBody.getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);
            }

            int statusCode = connection.getResponseCode();
            if (statusCode != 200) {
                // 记录错误响应
                InputStream errorStream = connection.getErrorStream();
                if (errorStream != null) {
                    try (BufferedReader br = new BufferedReader(new InputStreamReader(errorStream))) {
                        StringBuilder errorResponse = new StringBuilder();
                        String line;
                        while ((line = br.readLine()) != null) {
                            errorResponse.append(line);
                        }
                        System.err.println("Qwen API Error Response: " + errorResponse);
                    }
                }
                throw new RuntimeException("Qwen request failed with status code: " + statusCode);
            }

            try (InputStreamReader in = new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8);
                 BufferedReader br = new BufferedReader(in)) {
                StringBuilder responseBuilder = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) {
                    responseBuilder.append(line);
                }
                String responseJson = responseBuilder.toString();
                return parseResponse(responseJson);
            }
        } catch (Exception localModelError) {
            // 本地模型调用失败，降级到 MiniMax API
            System.err.println("Local Qwen model failed, fallback to MiniMax API. Error: "
                    + localModelError.getMessage());
            try {
                return generateResponseFromMiniMax(message);
            } catch (Exception miniMaxError) {
                throw new IllegalStateException(buildModelFailureSummary(
                        configuredApiError, localModelError, miniMaxError));
            }
        }
    }

    private String buildModelFailureSummary(
            Exception configuredApiError,
            Exception localModelError,
            Exception miniMaxError) {
        String configuredApiSummary = configuredApiError == null
                ? "OpenRouter API 未配置或后端未读取到 AGENT_API_KEY"
                : "OpenRouter API：" + safeMessage(configuredApiError);
        return configuredApiSummary
                + "；本地模型：" + safeMessage(localModelError)
                + "；MiniMax：" + safeMessage(miniMaxError);
    }

    private String safeMessage(Exception error) {
        if (error == null || error.getMessage() == null || error.getMessage().isBlank()) {
            return error == null ? "未知错误" : error.getClass().getSimpleName();
        }
        return error.getMessage().replaceAll("(?i)Bearer\\s+[A-Za-z0-9._-]+", "Bearer ***");
    }

    private ChatMessageDTO generateResponseFromOpenAiCompatibleApi(ChatMessageDTO message)
            throws Exception {
        URL url = new URL(agentApiUrl);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        configureTimeouts(connection);
        connection.setRequestMethod("POST");
        connection.setRequestProperty("Content-Type", "application/json");
        connection.setRequestProperty("Authorization", "Bearer " + agentApiKey);
        if (agentApiUrl.contains("openrouter.ai")) {
            connection.setRequestProperty("HTTP-Referer", "http://localhost:8008");
            connection.setRequestProperty("X-OpenRouter-Title", "SmartCommunity");
        }
        connection.setDoOutput(true);

        writeRequest(connection, buildRequestBody(message, agentApiModel, true));
        int statusCode = connection.getResponseCode();
        if (statusCode < 200 || statusCode >= 300) {
            throw new RuntimeException(
                    "Agent API request failed with status " + statusCode + ": "
                            + readResponse(connection.getErrorStream()));
        }
        return parseResponse(readResponse(connection.getInputStream()));
    }

    // MiniMax API 调用
    private ChatMessageDTO generateResponseFromMiniMax(ChatMessageDTO message) throws Exception {
        if (miniMaxApiKey == null || miniMaxApiKey.isBlank()) {
            throw new IllegalStateException("MINIMAX_API_KEY is not configured");
        }
        URL url = new URL(miniMaxApiUrl);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        configureTimeouts(connection);
        connection.setRequestMethod("POST");
        connection.setRequestProperty("Content-Type", "application/json");
        connection.setRequestProperty("Authorization", "Bearer " + miniMaxApiKey);
        connection.setDoOutput(true);

        String requestBody = buildMiniMaxRequestBody(message);
        try (OutputStream os = connection.getOutputStream()) {
            byte[] input = requestBody.getBytes(StandardCharsets.UTF_8);
            os.write(input, 0, input.length);
        }

        int statusCode = connection.getResponseCode();
        if (statusCode != 200) {
            InputStream errorStream = connection.getErrorStream();
            if (errorStream != null) {
                try (BufferedReader br = new BufferedReader(new InputStreamReader(errorStream))) {
                    StringBuilder errorResponse = new StringBuilder();
                    String line;
                    while ((line = br.readLine()) != null) {
                        errorResponse.append(line);
                    }
                    System.err.println("MiniMax API Error: " + errorResponse);
                }
            }
            throw new RuntimeException("MiniMax request failed with status code: " + statusCode);
        }

        try (InputStreamReader in = new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8);
             BufferedReader br = new BufferedReader(in)) {
            StringBuilder responseBuilder = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                responseBuilder.append(line);
            }
            return parseResponse(responseBuilder.toString());
        }
    }

    // 构建 MiniMax 请求体（支持文本、图片，可扩展视频）
    private String buildMiniMaxRequestBody(ChatMessageDTO message) throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode root = mapper.createObjectNode();
        root.put("model", miniMaxModel);
        ObjectNode thinking = mapper.createObjectNode();
        thinking.put("type", "disabled");  // 关闭深度思考，若需要开启则填 "enabled"
        root.set("thinking", thinking);

        ArrayNode messages = mapper.createArrayNode();

        // 系统消息
        ObjectNode systemMessage = mapper.createObjectNode();
        systemMessage.put("role", "system");
        systemMessage.put("content", "你是一个社区工作人员，请你为用户提供热心的服务。");
        messages.add(systemMessage);

        appendHistoryMessages(messages, message);

        // 用户消息
        ObjectNode userMessage = mapper.createObjectNode();
        userMessage.put("role", "user");

        boolean hasImage = message.getImage_url() != null && !message.getImage_url().isEmpty();

        if (hasImage) {
            ArrayNode userContent = mapper.createArrayNode();

            // 图片
            ObjectNode imageNode = mapper.createObjectNode();
            imageNode.put("type", "image_url");
            ObjectNode imageUrlNode = mapper.createObjectNode();
            imageUrlNode.put("url", message.getImage_url());
            imageUrlNode.put("detail", "default");
            imageNode.set("image_url", imageUrlNode);
            userContent.add(imageNode);

            // 文本
            if (message.getText() != null && !message.getText().isEmpty()) {
                ObjectNode textNode = mapper.createObjectNode();
                textNode.put("type", "text");
                textNode.put("text", message.getText());
                userContent.add(textNode);
            }

            userMessage.set("content", userContent);
        } else {
            userMessage.put("content", message.getText() != null ? message.getText() : "");
        }

        messages.add(userMessage);
        root.set("messages", messages);
        root.put("temperature", 0.7);
        root.put("max_tokens", 1000);

        return mapper.writeValueAsString(root);
    }

    // 原 buildRequestBody 保留，用于本地 Qwen 调用
    private String buildRequestBody(
            ChatMessageDTO message, String modelName, boolean openRouterRequest) throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode root = mapper.createObjectNode();
        root.put("model", modelName);

        ArrayNode messages = mapper.createArrayNode();

        // 系统消息
        ObjectNode systemMessage = mapper.createObjectNode();
        systemMessage.put("role", "system");
        // 统一系统提示，不再因为空图片而改变
        systemMessage.put("content", "你是一个社区工作人员，请你为用户提供热心的服务。");
        messages.add(systemMessage);

        appendHistoryMessages(messages, message);

        // 用户消息
        ObjectNode userMessage = mapper.createObjectNode();
        userMessage.put("role", "user");

        // 判断是否有有效图片
        boolean hasImage = message.getImage_url() != null && !message.getImage_url().isEmpty();

        if (hasImage) {
            // 有图片时，使用 array 类型的 content，包含图片和文本
            ArrayNode userContent = mapper.createArrayNode();

            // 图片部分
            ObjectNode imageContent = mapper.createObjectNode();
            imageContent.put("type", "image_url");
            ObjectNode imageUrlNode = mapper.createObjectNode();
            imageUrlNode.put("url", message.getImage_url());
            imageContent.set("image_url", imageUrlNode);
            userContent.add(imageContent);

            // 文本部分
            if (message.getText() != null && !message.getText().isEmpty()) {
                ObjectNode textContent = mapper.createObjectNode();
                textContent.put("type", "text");
                textContent.put("text", message.getText());
                userContent.add(textContent);
            }

            userMessage.set("content", userContent);
        } else {
            // 没有图片时，直接使用纯文本字符串作为 content
            userMessage.put("content", message.getText() != null ? message.getText() : "");
        }

        messages.add(userMessage);
        root.set("messages", messages);
        root.put("temperature", 0.3);
        if (openRouterRequest) {
            // 免费模型支持参数并不完全一致，使用通用的 max_tokens，避免因
            // reasoning_effort/max_completion_tokens 不受支持而触发知识库降级。
            root.put("max_tokens", 1600);
            // 社区客服重视稳定、短答。显式关闭可选推理，避免免费模型把
            // 全部输出额度用于 reasoning，最终以 length 结束且 content 为空。
            ObjectNode reasoning = mapper.createObjectNode();
            reasoning.put("enabled", false);
            root.set("reasoning", reasoning);
        } else {
            root.put("max_tokens", 1200);
        }
        return mapper.writeValueAsString(root);
    }

    private void appendHistoryMessages(ArrayNode messages, ChatMessageDTO request) {
        if (request.getHistory() == null || request.getHistory().isEmpty()) return;
        for (ChatMessageDTO item : request.getHistory()) {
            if (item == null || item.getText() == null || item.getText().isBlank()) continue;
            String role = "assistant".equals(item.getRole()) ? "assistant" : "user";
            ObjectNode historyMessage = objectMapper.createObjectNode();
            historyMessage.put("role", role);
            historyMessage.put("content", item.getText());
            messages.add(historyMessage);
        }
    }

    private void writeRequest(HttpURLConnection connection, String requestBody) throws IOException {
        try (OutputStream os = connection.getOutputStream()) {
            byte[] input = requestBody.getBytes(StandardCharsets.UTF_8);
            os.write(input, 0, input.length);
        }
    }

    private String readResponse(InputStream stream) throws IOException {
        if (stream == null) return "";
        try (BufferedReader reader =
                new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) response.append(line);
            return response.toString();
        }
    }

    private ChatMessageDTO parseResponse(String responseJson) throws Exception {
        JsonNode responseNode = objectMapper.readTree(responseJson);
        String assistantMessage = extractAssistantContent(responseNode);

        // 1. 移除 Emoji（避免入库报错）
        assistantMessage = removeNonBMP(assistantMessage);

        // 2. 过滤思考过程，只保留最终回复
        assistantMessage = extractFinalAnswer(assistantMessage);

        return new ChatMessageDTO("assistant", null, assistantMessage);
    }

    static String extractAssistantContent(JsonNode responseNode) {
        JsonNode choices = responseNode.path("choices");
        if (!choices.isArray() || choices.isEmpty()) {
            throw new IllegalStateException("模型响应缺少 choices：" + responseMetadata(responseNode, null));
        }

        JsonNode choice = choices.get(0);
        JsonNode content = choice.path("message").path("content");
        StringBuilder text = new StringBuilder();
        if (content.isTextual()) {
            text.append(content.textValue());
        } else if (content.isArray()) {
            for (JsonNode part : content) {
                if (part.isTextual()) {
                    text.append(part.textValue());
                } else if (part.path("text").isTextual()) {
                    text.append(part.path("text").textValue());
                }
            }
        }

        String answer = text.toString().trim();
        if (answer.isEmpty() || "null".equalsIgnoreCase(answer)) {
            throw new IllegalStateException("模型返回了空正文：" + responseMetadata(responseNode, choice));
        }
        return answer;
    }

    private static String responseMetadata(JsonNode responseNode, JsonNode choice) {
        String model = responseNode.path("model").asText("unknown");
        String finishReason = choice == null
                ? "unknown"
                : choice.path("finish_reason").asText("unknown");
        boolean hasReasoning = choice != null
                && !choice.path("message").path("reasoning").isMissingNode()
                && !choice.path("message").path("reasoning").isNull();
        return "model=" + model
                + ", finish_reason=" + finishReason
                + ", has_reasoning=" + hasReasoning;
    }

    private void configureTimeouts(HttpURLConnection connection) {
        connection.setConnectTimeout(connectTimeoutMs);
        connection.setReadTimeout(readTimeoutMs);
    }

    private String removeNonBMP(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        return str.replaceAll("[^\\u0000-\\uFFFF]", "");
    }
    /**
     * 去掉模型可能返回的思考标签，只保留面向用户的最终回答。
     * 普通文本不得按空格或标点截断。
     */
    static String extractFinalAnswer(String content) {
        if (content == null || content.isEmpty()) {
            return content;
        }

        Pattern finalAnswerPattern = Pattern.compile(
                "(?is)<\\s*final_answer\\s*>(.*?)<\\s*/\\s*final_answer\\s*>");
        Matcher finalAnswerMatcher = finalAnswerPattern.matcher(content);
        if (finalAnswerMatcher.find()) {
            return finalAnswerMatcher.group(1).trim();
        }

        String answer = content
                .replaceAll("(?is)<\\s*(?:think|reasoning)\\s*>.*?<\\s*/\\s*(?:think|reasoning)\\s*>", "")
                .replaceAll("(?is)<\\s*/?\\s*final_answer\\s*>", "")
                .trim();

        // 有些兼容接口只返回思考结束标签，最终答案位于该标签之后。
        Matcher closingTagMatcher = Pattern.compile(
                "(?is).*<\\s*/\\s*(?:think|reasoning)\\s*>\\s*(.+)$").matcher(content);
        if (closingTagMatcher.matches()) {
            answer = closingTagMatcher.group(1).trim();
        }

        return answer.isEmpty() ? content.trim() : answer;
    }
}
