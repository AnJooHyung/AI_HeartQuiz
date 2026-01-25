package com.heartquiz.api.friend.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;


public class FriendshipDtos {

    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FriendRequest {
        @NotNull
        private Long friendUserId;
    }

    @Getter
    @AllArgsConstructor
    public static class FriendResponse {
        private Long friendshipId;
        private String status;
    }

    // 친구 목록 조회 응답
    @Getter
    @AllArgsConstructor
    public static class FriendListResponse {
        private Long friendshipId;
        private Long friendUserId;
        private String friendNickname;
        private String friendEmail;
        private String status;
    }

    // 친구 요청 목록 조회 담당 (B입장)
    @Getter
    @AllArgsConstructor
    public static class FriendRequestResponse {
        private Long friendshipId;
        private Long senderUserId;
        private String senderNickname;
        private String status;
    }
}

