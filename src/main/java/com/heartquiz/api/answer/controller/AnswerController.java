package com.heartquiz.api.answer.controller;


import com.heartquiz.api.answer.dto.AnswerDtos;
import com.heartquiz.api.answer.entity.Answer;
import com.heartquiz.api.answer.service.AnswerService;
import com.heartquiz.api.common.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/sessions/{sessionId}/answers")
public class AnswerController {

    private final AnswerService answerService;

    @PostMapping
    public ApiResponse<String> submit(Authentication auth, @PathVariable Long sessionId, @RequestBody@Valid AnswerDtos.SubmitAnswersRequest req) {
        Long userId = (Long) auth.getPrincipal();
        // 서비스에 리스트 전체를 넘김
        answerService.submitAll(sessionId, userId, req);
        return ApiResponse.ok("제출 완료");
    }
}
