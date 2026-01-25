package com.heartquiz.api.notification.service;

import com.heartquiz.api.invite.entity.InviteStatus;
import com.heartquiz.api.invite.entity.InviteToken;
import com.heartquiz.api.invite.repo.InviteTokenRepository;
import com.heartquiz.api.notification.dto.NotificationDtos;
import com.heartquiz.api.session.entity.Session;
import com.heartquiz.api.session.repo.SessionRepository;
import com.heartquiz.api.user.entity.User;
import com.heartquiz.api.user.repo.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;


@Service
@RequiredArgsConstructor
public class NotificationService {

    private final InviteTokenRepository inviteRepo;
    private final SessionRepository sessionRepo;
    private final UserRepository userRepo;

    // 알림 목록 조회 (초대장 기반)
    @Transactional(readOnly = true)
    public List<NotificationDtos.InviteNotification> getInviteNotifications(Long userId) {

        // 나(userId)에게 온 대기 중(PENDING)인 초대장 찾기
        List<InviteToken> invites = inviteRepo.findAllByJoinerUserIdAndStatus(userId, InviteStatus.PENDING);

        List<NotificationDtos.InviteNotification> notifications = new ArrayList<>();

        for (InviteToken invite : invites) {
            // 이 초대장이 연결된 세션 정보 가져오기
            // 여기서는 아까 수정한대로 Long PK라고 가정하고 파싱합니다.
            Long sessionId = Long.parseLong(invite.getSessionId());

            Session session = sessionRepo.findById(sessionId).orElse(null);
            if (session == null) continue;

            // 3. 보낸 사람(세션 생성자) 이름 찾기
            String senderName = userRepo.findById(session.getCreatorUserId())
                    .map(User::getNickname)
                    .orElse("알 수 없음");

            // 4. 프론트엔드용 DTO 만들기
            notifications.add(NotificationDtos.InviteNotification.builder()
                    .id(invite.getToken()) // 토큰을 알림 ID처럼 사용
                    .type("quiz_received") // ★ 프론트엔드 화면 이동 트리거
                    .title("💌 새로운 질문지 도착")
                    .message(senderName + "님이 질문지를 보냈어요! 탭해서 답변해보세요.")
                    .senderNickname(senderName)
                    .sessionId(invite.getSessionId()) // String 형태의 ID
                    .createdAt(invite.getExpiresAt().minusSeconds(86400)) // 생성일(만료일-24시간) 역산 (또는 session.getCreateAt 사용)
                    .isRead(false) // 아직 안 읽음
                    .build());
        }

        return notifications;
    }

}