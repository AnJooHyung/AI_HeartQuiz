package com.heartquiz.api.notification.service;


import com.heartquiz.api.notification.dto.NotificationDtos;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
@RequiredArgsConstructor
public class NotificationService {

    public List<NotificationDtos.InviteNotification> getInviteNotifications(Long userId) {
        return List.of(); // 항상 빈 리스트
    }

}
