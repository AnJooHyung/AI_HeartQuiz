// JwtProvider가 토큰 파싱 담당, JwtAuthFilter는 요청마다 토큰을 검사해서 로그인 된 사용자로 만들어주는 역할
// src/main/java/com/heartquiz/api/security/JwtAuthFilter.java
package com.heartquiz.api.security;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.*;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtProvider jwtProvider;

    public JwtAuthFilter(JwtProvider jwtProvider) {
        this.jwtProvider = jwtProvider;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
// request: 들어오는 HTTP 요청
// response: 응답
// filterChain: 다음 필터로 넘기기 위한 체인
            throws ServletException, IOException {
        String auth= request.getHeader(HttpHeaders.AUTHORIZATION);
        if (auth !=null && auth.startsWith("Bearer ")) {
            String token= auth.substring(7);
            try {
                Long userId= jwtProvider.parseUserId(token);
                Authentication authentication=new UsernamePasswordAuthenticationToken(
                        userId,null, List.of((GrantedAuthority) () ->"ROLE_USER")
                );
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }catch (Exception ignored) {
// 토큰 문제면 인증 없이 진행 (보호 API는 Security가 막음)
            }
        }

        filterChain.doFilter(request, response);
    }
}

