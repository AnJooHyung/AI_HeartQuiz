package com.heartquiz.api.chat.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

public class ChatDtos {

    // 프론트엔드 -> 백엔드
    @Getter
    @NoArgsConstructor
    public static class FollowupRequest {
        @JsonProperty("situation_text")
        private String situationText;

        @JsonProperty("existing_qa")
        private List<QAPair> existingQa;
    }

    // 질문-답변 쌍 (내부용)
    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class QAPair {
        private String question;
        private String answer;
    }

    // 백엔드 -> 프론트엔드
    @Getter
    @Builder
    @AllArgsConstructor
    public static class FollowupResponse {
        private String question; // AI가 만든 다음 질문
    }
}