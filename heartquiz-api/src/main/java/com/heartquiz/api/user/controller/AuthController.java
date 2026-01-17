// src/main/java/com/heartquiz/api/user/controller/AuthController.java
package com.heartquiz.api.user.controller;

import com.heartquiz.api.common.ApiResponse;
import com.heartquiz.api.user.dto.AuthDtos;
import com.heartquiz.api.user.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ApiResponse<AuthDtos.TokenResponse> register(@RequestBody @Valid AuthDtos.RegisterRequest req) {
        return ApiResponse.ok(authService.register(req));
    }

    @PostMapping("/login")
    public ApiResponse<AuthDtos.TokenResponse> login(@RequestBody @Valid AuthDtos.LoginRequest req) {
        return ApiResponse.ok(authService.login(req)); // TokenResponse를 그대로 반환
    }

    @GetMapping("/search")
    public ApiResponse<AuthDtos.TokenResponse> search(@RequestBody @Valid AuthDtos.SearchRequest req) {
        return ApiResponse.ok(authService.search(req));
    }
}
