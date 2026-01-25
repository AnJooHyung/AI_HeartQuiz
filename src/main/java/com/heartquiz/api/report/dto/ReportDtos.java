package com.heartquiz.api.report.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

public class ReportDtos {

    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ReportResponse {

        private Long session_id;

        private int score;

        // ▼▼▼ [수정] 줄글(summary) 대신 프론트엔드가 원하는 필드들로 변경 ▼▼▼

        private String a_thought;       // A의 속마음

        private String b_thought;       // B의 속마음

        private String mediation_title; // AI 중재 메시지 (제목/내용)

        private String a_detail_for_b;    // A가 B에게 전할 말

        private String b_detail_for_a;    // B가 A에게 전할 말

        private List<String> conversation_tips; // 대화 팁

        private String user_a_name;

        private String user_b_name;
    }
}
