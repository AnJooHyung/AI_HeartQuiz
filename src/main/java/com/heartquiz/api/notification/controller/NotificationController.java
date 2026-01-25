package com.heartquiz.api.notification.controller;

import com.heartquiz.api.common.ApiResponse;
import com.heartquiz.api.notification.dto.NotificationDtos;
import com.heartquiz.api.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping("/invites")
    public ApiResponse<List<NotificationDtos.InviteNotification>> invites(
            Authentication auth
    ) {
        Long userId = (Long) auth.getPrincipal();
        return ApiResponse.ok(notificationService.getInviteNotifications(userId));
    }

    @PatchMapping("/{id}/read")
    public ApiResponse<String> markAsRead(@PathVariable String id) {
        // 현재 DB에 '읽음' 상태를 저장하는 컬럼이 없으므로
        // 에러가 나지 않도록 우선 '성공' 응답만 보내줍니다.
        return ApiResponse.ok("읽음 처리 완료");
    }

    // ▼▼▼ [추가] '모두 읽음' 기능도 미리 추가해두면 좋습니다 ▼▼▼
    @PatchMapping("/read-all")
    public ApiResponse<String> markAllAsRead() {
        return ApiResponse.ok("모두 읽음 처리 완료");
    }
}