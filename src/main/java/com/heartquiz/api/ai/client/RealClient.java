package com.heartquiz.api.ai.client;

import com.heartquiz.api.ai.dto.AiRequestDtos;
import com.heartquiz.api.ai.dto.AiResponseDtos;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Component
@Primary
@RequiredArgsConstructor
public class RealClient implements AiClient {

    private final RestTemplate restTemplate;

    // application.yml에 ai.server.url: http://localhost:8001 설정 필요
    // 없으면 기본값 사용
    @Value("${ai.server.url:http://localhost:8001}")
    private String aiServerUrl;

    @Override
    public AiResponseDtos.FollowupResponse generateFollowup(AiRequestDtos.FollowupRequest request) {
        String url = aiServerUrl + "/ai/followup";
        log.info("AI 호출: 꼬리질문 생성 (Session: {})", request.getSessionId());
        return restTemplate.postForObject(url, request, AiResponseDtos.FollowupResponse.class);
    }

    @Override
    public AiResponseDtos.BQuestionsResponse generateBQuestions(AiRequestDtos.BQuestionsRequest request) {
        String url = aiServerUrl + "/ai/b-questions";
        log.info("AI 호출: B 질문 생성 (Session: {})", request.getSessionId());
        return restTemplate.postForObject(url, request, AiResponseDtos.BQuestionsResponse.class);
    }

    @Override
    public AiResponseDtos.ReportResponse generateReport(AiRequestDtos.ReportRequest request) {
        String url = aiServerUrl + "/ai/report";
        log.info("AI 호출: 리포트 생성 (Session: {})", request.getSessionId());
        return restTemplate.postForObject(url, request, AiResponseDtos.ReportResponse.class);
    }
}