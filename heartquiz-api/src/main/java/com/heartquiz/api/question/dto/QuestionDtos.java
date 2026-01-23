package com.heartquiz.api.question.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

public class QuestionDtos {

    @Getter@AllArgsConstructor
    public static class QuestionItem {
        private Long questionId;
        private int orderNo;
        private String text;
    }

    @Getter@AllArgsConstructor
    public static class QuestionResponse {
        private Long sessionId;
        private List<QuestionItem> questions;
    }
}
