// src/main/java/com/heartquiz/api/user/controller/UserController.java
package com.heartquiz.api.user.controller;

import com.heartquiz.api.common.ApiResponse;
import com.heartquiz.api.user.entity.User;
import com.heartquiz.api.user.repo.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/users")
public class UserController {

    private final UserRepository userRepository;

    @GetMapping("/me")
    public ApiResponse<?> me(Authentication authentication) {
        Long userId = Long.valueOf(authentication.getName());

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("유저 없음"));

        return ApiResponse.ok(new MeResponse(user.getId(), user.getEmail(), user.getNickname()));
    }

    public record MeResponse(Long id, String email, String nickname) {}
}
