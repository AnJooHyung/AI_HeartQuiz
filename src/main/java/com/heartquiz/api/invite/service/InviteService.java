// src/main/java/com/heartquiz/api/invite/service/InviteService.java
package com.heartquiz.api.invite.service;

import com.heartquiz.api.friend.entity.Friendship;
import com.heartquiz.api.friend.repo.FriendshipRepository;
import com.heartquiz.api.invite.dto.InviteDtos;
import com.heartquiz.api.invite.entity.InviteStatus;
import com.heartquiz.api.invite.entity.InviteToken;
import com.heartquiz.api.invite.repo.InviteTokenRepository;
import com.heartquiz.api.session.entity.Session;
import com.heartquiz.api.session.repo.SessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class InviteService {

    private final InviteTokenRepository inviteRepo;
    private final SessionRepository sessionRepo;
    private final FriendshipRepository friendshipRepo;

    public InviteDtos.CreateInviteResponse createInvite(String sessionId, Long requesterUserId, Long joinerUserId) {
        Session s = sessionRepo.findById(Long.parseLong(sessionId))
                .orElseThrow(() -> new IllegalArgumentException("세션이 존재하지 않습니다."));
        // 세션을 만든 사람(A)만 파트너를 지정할 수 있다. 없으면 누구나 남의 세션에 자기를 B로 넣을 수 있다.
        if (!s.getCreatorUserId().equals(requesterUserId)) {
            throw new AccessDeniedException("초대 생성 권한이 없습니다. (세션 생성자만 초대 가능)");
        }

        s.setPartnerUserId(joinerUserId);
        s.setStatus(Session.Status.ONGOING); // 목록에 뜨도록 상태 변경
        sessionRepo.save(s);

        String token = UUID.randomUUID().toString().replace("-", "");
        Instant exp = Instant.now().plusSeconds(60 * 60 * 24); // 24h

        InviteToken it = InviteToken.builder()
                .token(token)
                .sessionId(sessionId)
                .expiresAt(exp)
                .usedCount(0)
                .joinerUserId(joinerUserId)
                .status(InviteStatus.PENDING)
                .build();

        inviteRepo.save(it);

        String url = "heartquiz://invite?token=" + token;
        return new InviteDtos.CreateInviteResponse(token, url, exp.toString());
    }

    public InviteDtos.ValidateInviteResponse validate(String token) {
        InviteToken it = inviteRepo.findByToken(token)
                .orElseThrow(() -> new IllegalArgumentException("초대 토큰이 유효하지 않습니다."));
        boolean expired = Instant.now().isAfter(it.getExpiresAt());
        return new InviteDtos.ValidateInviteResponse(it.getSessionId(), expired, it.getUsedCount());
    }

    // ✅ B join: Friendship(PENDING) 생성 + InviteToken.joinerUserId 기록
    public InviteDtos.JoinResponse join(String token, Long joinUserId) {
        InviteToken it = inviteRepo.findByToken(token)
                .orElseThrow(() -> new IllegalArgumentException("초대 토큰이 유효하지 않습니다."));
        if (Instant.now().isAfter(it.getExpiresAt())) {
            throw new IllegalArgumentException("초대 토큰이 만료되었습니다.");
        }

        Session s = sessionRepo.findBysessionId(it.getSessionId())
                .orElseThrow(() -> new IllegalArgumentException("세션이 존재하지 않습니다."));

        Long a = s.getCreatorUserId();
        Long b = joinUserId;

        if (a.equals(b)) {
            return new InviteDtos.JoinResponse(s.getSessionId(), "ACCEPTED", "본인 초대 링크입니다.");
        }

        long userA = Math.min(a, b);
        long userB = Math.max(a, b);

        Friendship fr = friendshipRepo.findByUserAAndUserB(userA, userB)
                .orElseGet(() -> friendshipRepo.save(Friendship.builder()
                        .userA(userA)
                        .userB(userB)
                        .status(Friendship.Status.PENDING)
                        .build()));

        // ✅ joiner 기록(승인 API에서 사용)
        it.setJoinerUserId(joinUserId);
        it.setUsedCount(it.getUsedCount() + 1);
        inviteRepo.save(it);

        return new InviteDtos.JoinResponse(
                s.getSessionId(),
                fr.getStatus().name(),
                "join 완료. A 승인 후 답변 가능"
        );
    }

    // ✅ A 승인: Friendship을 ACCEPTED로 변경
    @Transactional
    public InviteDtos.ApproveJoinResponse approveJoin(String token, Long approverUserId) {
        InviteToken it = inviteRepo.findByToken(token)
                .orElseThrow(() -> new IllegalArgumentException("초대 토큰이 유효하지 않습니다."));
        if (Instant.now().isAfter(it.getExpiresAt())) {
            throw new IllegalArgumentException("초대 토큰이 만료되었습니다.");
        }

        Session s = sessionRepo.findBysessionId(it.getSessionId())
                .orElseThrow(() -> new IllegalArgumentException("세션이 존재하지 않습니다."));

        // 승인자는 반드시 세션 생성자(A)
        if (!s.getCreatorUserId().equals(approverUserId)) {
            throw new IllegalStateException("초대 승인 권한이 없습니다. (세션 생성자만 승인 가능)");
        }

        Long joinerUserId = it.getJoinerUserId();
        if (joinerUserId == null) {
            throw new IllegalStateException("아직 상대(B)가 join 하지 않았습니다.");
        }

        long a = s.getCreatorUserId();
        long b = joinerUserId;

        long userA = Math.min(a, b);
        long userB = Math.max(a, b);

        Friendship fr = friendshipRepo.findByUserAAndUserB(userA, userB)
                .orElseGet(() -> Friendship.builder()
                        .userA(userA)
                        .userB(userB)
                        .status(Friendship.Status.PENDING)
                        .build());

        fr.setStatus(Friendship.Status.ACCEPTED);
        Friendship saved = friendshipRepo.save(fr);

        return new InviteDtos.ApproveJoinResponse(
                s.getSessionId(),
                saved.getId(),
                saved.getStatus().name(),
                a,
                b
        );
    }
}