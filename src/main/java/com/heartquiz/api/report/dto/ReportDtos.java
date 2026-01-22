package com.heartquiz.api.report.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

public class ReportDtos {

    @Getter@AllArgsConstructor
    public static class ReportResponse {
        private Long sessionId;
        private int score;
        private String summary;
    }
}
