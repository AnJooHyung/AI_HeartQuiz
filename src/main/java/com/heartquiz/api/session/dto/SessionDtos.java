package com.heartquiz.api.session.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

public class SessionDtos {

    @Getter
    @Setter
    public static class CreateSessionRequest {
        @NotBlank
        @Size(min = 10, message = "상황 설명은 최소 10자 이상 입력하세요.")
        private String situationText;
    }

    @Getter
    @AllArgsConstructor
    public static class CreateSessionResponse {
        private Long sessionId;
        private String status;
    }
}
