package com.heartquiz.api.ai.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

public class AiRequestDtos {

    // 공통으로 쓰이는 QA 쌍 (Python: FollowupQA)
    @Getter @Builder @AllArgsConstructor @NoArgsConstructor
    public static class FollowupQaPair {
        private String question;
        private String answer;
    }

    // 꼬리질문 요청 (Python: FollowupIn)
    @Getter @Builder @AllArgsConstructor @NoArgsConstructor
    public static class FollowupRequest {
        @JsonProperty("session_id")
        private String sessionId;

        @JsonProperty("user_a_id")
        private String userAId;

        @JsonProperty("user_a_name")
        private String userAName;

        @JsonProperty("situation_text")
        private String situationText;

        @JsonProperty("history_qna")
        private List<FollowupQaPair> historyQna;
    }

    // B 질문 생성 요청 (Python: BQuestionsIn)
    @Getter @Builder @AllArgsConstructor @NoArgsConstructor
    public static class BQuestionsRequest {
        @JsonProperty("session_id")
        private String sessionId;

        @JsonProperty("user_a_id")
        private String userAId;

        @JsonProperty("user_a_name")
        private String userAName;

        @JsonProperty("user_b_name")
        private String userBName;

        @JsonProperty("situation_text")
        private String situationText;

        @JsonProperty("a_followup_qa")
        private List<FollowupQaPair> aFollowupQa;
    }

    // 리포트 생성 요청 (Python: ReportIn)
    @Getter @Builder @AllArgsConstructor @NoArgsConstructor
    public static class ReportRequest {
        @JsonProperty("session_id")
        private String sessionId;

        @JsonProperty("user_a_name")
        private String userAName;

        @JsonProperty("user_b_name")
        private String userBName;

        @JsonProperty("a_situation_text")
        private String aSituationText;

        @JsonProperty("a_followup_qa")
        private List<FollowupQaPair> aFollowupQa;

        @JsonProperty("b_questions")
        private List<String> bQuestions;

        @JsonProperty("b_answers")
        private List<String> bAnswers;
    }
}