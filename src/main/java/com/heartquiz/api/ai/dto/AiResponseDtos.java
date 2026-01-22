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

        private String summary;

        @JsonProperty("a_emotions")
        private List<String> aEmotions;

        @JsonProperty("b_emotions")
        private List<String> bEmotions;

        private List<String> misunderstandings;

        @JsonProperty("conversation_tips")
        private List<String> conversationTips;
    }
}