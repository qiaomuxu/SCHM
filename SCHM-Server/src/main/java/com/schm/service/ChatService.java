package com.schm.service;

import com.schm.dto.ChatDTO;
import com.schm.entity.ChatMessage;
import com.schm.repository.ChatMessageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.client.SimpleClientHttpRequestFactory;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class ChatService {
    @Autowired
    private ChatMessageRepository chatMessageRepository;

    @Value("${deepseek.api-url}")
    private String apiUrl;

    @Value("${deepseek.model}")
    private String model;

    @Value("${deepseek.api-key}")
    private String apiKey;

    private static final String SYSTEM_PROMPT = "你是一位温暖、专业的校园健康助手，名为\"小健\"。请用亲切、自然的语言与用户交流，就像朋友间的健康咨询一样。回答要：\n1. 简洁易懂，避免过于专业的术语\n2. 亲切温暖，像朋友聊天\n3. 科学准确，提供实用的健康建议\n4. 如有严重症状，主动提醒就医\n\n请用流畅自然的语言回答。";

    public String chat(Long userId, String userType, ChatDTO chatDTO) {
        String userMessage = chatDTO.getMessage();

        String response = callAI(userMessage);

        ChatMessage chatMessage = new ChatMessage();
        chatMessage.setUserId(userId);
        chatMessage.setUserType(userType);
        chatMessage.setMessage(userMessage);
        chatMessage.setResponse(response);
        chatMessage.setCreateTime(LocalDateTime.now());
        chatMessageRepository.insert(chatMessage);

        return response;
    }

    public List<ChatMessage> getChatHistory(Long userId) {
        return chatMessageRepository.findByUserId(userId);
    }

    private String callAI(String userMessage) {
        try {
            SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
            factory.setConnectTimeout(30000);
            factory.setReadTimeout(60000);
            RestTemplate restTemplate = new RestTemplate(factory);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", model);

            List<Map<String, Object>> messages = new ArrayList<>();

            Map<String, Object> systemMsg = new HashMap<>();
            systemMsg.put("role", "system");
            systemMsg.put("content", SYSTEM_PROMPT);
            messages.add(systemMsg);

            Map<String, Object> userMsg = new HashMap<>();
            userMsg.put("role", "user");
            userMsg.put("content", userMessage);
            messages.add(userMsg);

            requestBody.put("messages", messages);
            requestBody.put("temperature", 0.7);
            requestBody.put("max_tokens", 1000);
            requestBody.put("stream", false);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            ResponseEntity<Map> response = restTemplate.exchange(
                    apiUrl,
                    HttpMethod.POST,
                    entity,
                    Map.class
            );

            if (response.getBody() != null) {
                Map<String, Object> body = response.getBody();
                List<Map<String, Object>> choices = (List<Map<String, Object>>) body.get("choices");
                if (choices != null && !choices.isEmpty()) {
                    Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");
                    if (message != null) {
                        Object contentObj = message.get("content");
                        if (contentObj != null) {
                            String content = contentObj.toString().trim();
                            return content;
                        }
                    }
                }
            }

            return "抱歉，AI服务暂时不可用，请稍后再试。";

        } catch (Exception e) {
            e.printStackTrace();
            return "AI服务暂时不可用，请稍后再试。错误：" + e.getMessage();
        }
    }
}
