package com.heartquiz.api.chat.controller;

import com.heartquiz.api.chat.dto.ChatDtos;
import com.heartquiz.api.chat.service.ChatService;
import com.heartquiz.api.common.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/sessions/{sessionId}/chat")
public class ChatController {

    private final ChatService chatService;

    // 꼬리질문 생성 요청 처리
    @PostMapping("/followup")
    public ApiResponse<ChatDtos.FollowupResponse> generateFollowup(
            Authentication auth,
            @PathVariable Long sessionId,
            @RequestBody ChatDtos.FollowupRequest req
    ) {
        Long userId = (Long) auth.getPrincipal();
        return ApiResponse.ok(chatService.generateFollowup(sessionId, userId, req));
    }
}