package com.heartquiz.api.ai.client;

import com.heartquiz.api.ai.dto.AiRequestDtos;
import com.heartquiz.api.ai.dto.AiResponseDtos;

public interface AiClient {
    // 꼬리질문 생성 (A 답변 후)
    AiResponseDtos.FollowupResponse generateFollowup(AiRequestDtos.FollowupRequest request);

    // B 질문 5개 생성 (A 꼬리질문 완료 후)
    AiResponseDtos.BQuestionsResponse generateBQuestions(AiRequestDtos.BQuestionsRequest request);

    // 리포트 생성 (B 답변 완료 후)
    AiResponseDtos.ReportResponse generateReport(AiRequestDtos.ReportRequest request);
}
