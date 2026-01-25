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

    @Getter
    @NoArgsConstructor
    public static class InviteRequest {
        @JsonProperty("friend_id")
        private Long friendId;
    }

    // ▼▼▼ [추가 2] 목록 조회 응답용 (프론트: partner_nickname 필요) ▼▼▼
    @Getter @Builder @AllArgsConstructor @NoArgsConstructor
    public static class ListResponse {
        private List<SessionItem> sessions;
    }

    @Getter @Builder @AllArgsConstructor @NoArgsConstructor
    public static class SessionItem {

        private Long sessionId;

        private String partnerNickname; // 여기에 친구 이름이 들어갑니다!

        private String status;

        private LocalDateTime createdAt;
    }
}
