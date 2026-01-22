// src/main/java/com/heartquiz/api/user/service/AuthService.java
package com.heartquiz.api.user.service;

import com.heartquiz.api.security.JwtProvider;
import com.heartquiz.api.user.dto.AuthDtos;
import com.heartquiz.api.user.entity.User;
import com.heartquiz.api.user.repo.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final JwtProvider jwtProvider;
    private final PasswordEncoder passwordEncoder;

    public AuthDtos.TokenResponse register(AuthDtos.RegisterRequest req) {
        userRepository.findByEmail(req.getEmail()).ifPresent(u -> {
            throw new IllegalArgumentException("이미 가입된 이메일입니다.");
        });

        User user = User.builder()
                .email(req.getEmail())
                .passwordHash(passwordEncoder.encode(req.getPassword()))
                .nickname(req.getNickname())
                .build();

        userRepository.save(user);

        String token = jwtProvider.createToken(user.getId());
        return new AuthDtos.TokenResponse(token, user.getNickname());
    }

    public AuthDtos.TokenResponse login(AuthDtos.LoginRequest req) {
        User user = userRepository.findByEmail(req.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("이메일/비밀번호가 올바르지 않습니다."));
        // 이해 안가는 부분 Security Encoder에 passwordEncoder를 빈으로 생성했는데 빈에서 가져오지 않는 이유 -> 그냥 테스트용
        System.out.println("BCrypt 직접검증=" + new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder()
                .matches(req.getPassword(), user.getPasswordHash()));
        System.out.println("Spring encoder=" + passwordEncoder.getClass());

        if (!passwordEncoder.matches(req.getPassword(), user.getPasswordHash())) {
            throw new IllegalArgumentException("이메일/비밀번호가 올바르지 않습니다.");
        }

        String token = jwtProvider.createToken(user.getId());
        return new AuthDtos.TokenResponse(token, user.getNickname()); // 로그인 이후에 로그인한 사람의 정보(닉네임를 불러오기위해
    }
    // userA가 userB를 찾기
    public List<AuthDtos.SearchResponse> search(String keyword, long loginUserId) {
        return userRepository.findByNickname(keyword)
                .stream()
                // 자기 자신은 검색 결과에서 제외
                .filter(user -> !user.getId().equals(loginUserId))
                .map(user -> new AuthDtos.SearchResponse(
                        user.getId(),
                        user.getEmail(),
                        user.getNickname()
                ))
                .toList();
    }
}
