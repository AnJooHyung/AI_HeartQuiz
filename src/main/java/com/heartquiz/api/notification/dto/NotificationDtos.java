
package com.heartquiz.api.notification.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

public class NotificationDtos {

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class InviteNotification {
        private String id;

        // 프론트엔드 라우팅용
        private String type;

        private String title;
        private String message;

        private String senderNickname;

        private Instant createdAt;

        private String sessionId;

        private boolean isRead;
    }
}
