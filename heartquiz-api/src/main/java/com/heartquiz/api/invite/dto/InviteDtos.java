package com.heartquiz.api.invite.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

public class InviteDtos {

    @Getter@AllArgsConstructor
    public static class CreateInviteResponse {
        private String token;
        private String url;
        private String expireAt;
    }

    @Getter@AllArgsConstructor
    public static class ValidateInviteResponse {
        private Long sessionId;
        private boolean expired;
        private int usedCount;
    }

    @Getter@AllArgsConstructor
    public static class JoinResponse {
        private Long sessionId;
        private String friendshipStatus;
        private String message;
    }

    @Getter
    @AllArgsConstructor
    public static class ApproveJoinResponse { // A가 승인했을 때 응답
        private Long sessionId;
        private Long friendId;      // friendship row id (있으면)
        private String status;      // "ACCEPTED"
        private Long inviterUserId; // A
        private Long joinerUserId;  // B
    }
}
