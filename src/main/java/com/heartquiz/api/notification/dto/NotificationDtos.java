
package com.heartquiz.api.notification.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.Instant;

public class NotificationDtos {

    @Getter
    @AllArgsConstructor
    public static class InviteNotification {
        private String token;
        private Long sessionId;
        private Instant expiresAt;
    }
}
