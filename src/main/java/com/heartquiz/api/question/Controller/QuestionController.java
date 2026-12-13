package com.heartquiz.api.question.Controller;

import com.heartquiz.api.common.ApiResponse;
import com.heartquiz.api.question.dto.QuestionDtos;
import com.heartquiz.api.question.service.QuestionService;
import com.heartquiz.api.session.service.SessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/sessions/{sessionId}")
public class QuestionController {
    private final QuestionService questionService;
    private final SessionService sessionService;

    // 질문지 생성 요청
    @PostMapping("/questions/generate")
    public ApiResponse<QuestionDtos.QuestionResponse> generate(
            Authentication auth,
            @PathVariable Long sessionId, // URL의 ID는 무시
            @RequestBody QuestionDtos.GenerateRequest req // [핵심] 데이터를 Body에서 받음
    ) {
        Long userId = (Long) auth.getPrincipal();
        // req를 넘겨서 진짜 세션을 만들게 함.
        return ApiResponse.ok(questionService.generate(userId, req));
    }

    @GetMapping("/questions")
    public ApiResponse<QuestionDtos.QuestionResponse> get(Authentication auth, @PathVariable Long sessionId) {
        sessionService.requireParticipant(sessionId, (Long) auth.getPrincipal());
        return ApiResponse.ok(questionService.get(sessionId));
    }
}