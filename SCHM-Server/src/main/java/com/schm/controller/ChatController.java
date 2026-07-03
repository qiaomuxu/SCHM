package com.schm.controller;

import com.schm.config.JwtAuthenticationFilter.UserPrincipal;
import com.schm.dto.ApiResponse;
import com.schm.dto.ChatDTO;
import com.schm.entity.ChatMessage;
import com.schm.service.ChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chat")
public class ChatController {
    @Autowired
    private ChatService chatService;

    @PostMapping
    public ApiResponse<Map<String, String>> chat(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @RequestBody ChatDTO chatDTO) {
        String response = chatService.chat(userPrincipal.getId(), userPrincipal.getUserType(), chatDTO);
        return ApiResponse.success(Map.of("response", response));
    }

    @GetMapping("/history")
    public ApiResponse<List<ChatMessage>> getChatHistory(@AuthenticationPrincipal UserPrincipal userPrincipal) {
        return ApiResponse.success(chatService.getChatHistory(userPrincipal.getId()));
    }
}
