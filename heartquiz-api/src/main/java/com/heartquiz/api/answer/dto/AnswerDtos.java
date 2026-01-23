package com.heartquiz.api.answer.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

public class AnswerDtos {

    @Getter
    @Setter
    public static class SubmitAnswerRequest {

        @NotNull
        private Long questionId;

        @NotBlank
        @Size(min = 1, max = 2000, message = "답변은 1~2000자")
        private String text;

        @NotBlank
        private String role;
    }

    @Getter@Setter
    @AllArgsConstructor
    public static class SubmitAnswerResponse {
        private Long answerId;
        private int answeredCount;
    }
}
