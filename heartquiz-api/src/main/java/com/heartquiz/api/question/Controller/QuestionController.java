package com.heartquiz.api.question.Controller;

import com.heartquiz.api.common.ApiResponse;
import com.heartquiz.api.question.dto.QuestionDtos;
import com.heartquiz.api.question.service.QuestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/sessions/{sessionId}")
public class QuestionController {
    private final QuestionService questionService;

    @PostMapping("/questions/generate")
    public ApiResponse<QuestionDtos.QuestionResponse> generate(Authentication auth, @PathVariable Long sessionId) {
        Long userId= (Long) auth.getPrincipal();
        return ApiResponse.ok(questionService.generate(sessionId, userId));
    }

    @GetMapping("/questions")
    public ApiResponse<QuestionDtos.QuestionResponse> get(@PathVariable Long sessionId) {
// 질문 조회는 링크 진입 B도 필요하니 일단 공개(필요하면 Step4 이후 권한 강화)
        return ApiResponse.ok(questionService.get(sessionId));
    }
}

