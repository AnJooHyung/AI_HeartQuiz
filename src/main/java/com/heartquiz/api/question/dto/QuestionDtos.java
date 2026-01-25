package com.heartquiz.api.question.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

public class QuestionDtos {

    // [요청] 질문 생성 요청
    @Getter
    @NoArgsConstructor
    public static class GenerateRequest {
        @JsonProperty("user_a_id")
        private String userAId;

        @JsonProperty("user_b_name")
        private String userBName;

        @JsonProperty("situation_text")
        private String situationText;

        @JsonProperty("followup_qa")
        private List<FollowupPairDto> followupQa;
    }

    @Getter
    @NoArgsConstructor
    public static class FollowupPairDto {
        private String question;
        private String answer;
    }

    //  앱으로 보낼 결과 (여기가 중요!)
    @Getter
    @AllArgsConstructor
    @Builder
    public static class QuestionResponse {

        @JsonProperty("session_id")
        private String sessionId;

        // 타입 맞추기 (객체 리스트 -> 문자열 리스트)
        // 앱이 List<String>을 원하므로, String만 보냅니다.
        private List<QuestionItem> questions;
    }

    @Getter
    @AllArgsConstructor
    @Builder
    public static class QuestionItem {
        private Long questionId;
        private int orderNo;
        private String text;
    }
}