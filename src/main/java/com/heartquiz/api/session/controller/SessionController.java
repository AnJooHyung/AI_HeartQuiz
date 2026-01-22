package com.heartquiz.api.session.controller;

import com.heartquiz.api.common.ApiResponse;
import com.heartquiz.api.session.dto.SessionDtos;
import com.heartquiz.api.session.service.SessionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication; // 나중에 필요
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/sessions")
public class SessionController {

    private final SessionService sessionService;

    @PostMapping
     public ApiResponse<SessionDtos.CreateSessionResponse> create(Authentication auth, @RequestBody @Valid SessionDtos.CreateSessionRequest req) {
         Long userId = (Long) auth.getPrincipal();

        return ApiResponse.ok(sessionService.create(userId, req));
    }
}
