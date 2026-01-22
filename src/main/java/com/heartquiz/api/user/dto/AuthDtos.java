// src/main/java/com/heartquiz/api/user/dto/AuthDtos.java
package com.heartquiz.api.user.dto;

import jakarta.validation.constraints.*;
import lombok.*;

public class AuthDtos {

    @Getter @Setter
    public static class RegisterRequest { // 등록요청
        @Email @NotBlank
        private String email;

        @NotBlank @Size(min = 8, message = "비밀번호는 최소 8자")
        private String password;

        @NotBlank @Size(min = 2, max = 20, message = "닉네임은 2~20자")
        private String nickname;
    }

    @Getter @Setter
    public static class LoginRequest {
        @Email @NotBlank
        private String email;

        @NotBlank
        private String password;
    }
    // 검색했을 때의 반응
    @Getter@AllArgsConstructor
    public static class SearchResponse {
        private Long userId;
        private String email;
        private String nickname;
    }

    @Getter @AllArgsConstructor
    public static class TokenResponse {
        private String accessToken;
        private String nickname;
    }
}
