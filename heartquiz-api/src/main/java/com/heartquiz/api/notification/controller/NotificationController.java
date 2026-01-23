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
}
