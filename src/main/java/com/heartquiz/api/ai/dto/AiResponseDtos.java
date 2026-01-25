package com.heartquiz.api.ai.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

public class AiResponseDtos {

    @Getter @NoArgsConstructor @ToString
    public static class FollowupResponse {
        @JsonProperty("session_id")
        private String sessionId;

        @JsonProperty("followup_question")
        private String followupQuestion;
    }

    @Getter @NoArgsConstructor @ToString
    public static class BQuestionsResponse {
        @JsonProperty("session_id")
        private String sessionId;

        private List<String> questions;
    }

    @Getter @NoArgsConstructor @ToString
    public static class ReportResponse {
        @JsonProperty("session_id")
        private String sessionId;

        // A가 느낀 상황 요약
        @JsonProperty("a_summary")
        private String aSummary;

        // B가 느낀 상황 요약
        @JsonProperty("b_summary")
        private String bSummary;

        // AI 중재 메시지
        @JsonProperty("ai_message")
        private String aiMessage;

        // A에게 보여질 B의 시선
        @JsonProperty("b_view_for_a")
        private String bViewForA;

        // B에게 보여질 A의 시선
        @JsonProperty("a_view_for_b")
        private String aViewForB;

        // 대화 추천 소재
        @JsonProperty("conversation_tips")
        private List<String> conversationTips;
    }
}