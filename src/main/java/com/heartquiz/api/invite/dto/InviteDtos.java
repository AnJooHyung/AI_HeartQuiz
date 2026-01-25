// src/main/java/com/heartquiz/api/invite/dto/InviteDtos.java
package com.heartquiz.api.invite.dto;

import lombok.*;

public class InviteDtos {

    @Getter @AllArgsConstructor
    public static class CreateInviteResponse {
        private String token;
        private String url; // 앱 딥링크/웹 링크용
        private String expiresAt;
    }

    @Getter @AllArgsConstructor
    public static class ValidateInviteResponse {
        private String sessionId;
        private boolean expired;
        private int usedCount;
    }

    @Getter @AllArgsConstructor
    public static class JoinResponse {
        private String sessionId;
        private String friendshipStatus; // PENDING/ACCEPTED
        private String message;
    }

    @Getter
    @AllArgsConstructor
    public static class ApproveJoinResponse {
        private String sessionId;
        private Long friendId;      // friendship row id (있으면)
        private String status;      // "ACCEPTED"
        private Long inviterUserId; // A
        private Long joinerUserId;  // B
    }

    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateInviteRequest {
        private Long targetUserId;
    }

}