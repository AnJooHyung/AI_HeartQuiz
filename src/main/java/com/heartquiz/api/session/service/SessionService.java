package com.heartquiz.api.session.service;

import com.heartquiz.api.answer.entity.Answer;
import com.heartquiz.api.answer.repo.AnswerRepository;
import com.heartquiz.api.invite.entity.InviteToken;
import com.heartquiz.api.invite.repo.InviteTokenRepository;
import com.heartquiz.api.session.dto.SessionDtos;
import com.heartquiz.api.session.entity.Session;
import com.heartquiz.api.session.repo.SessionRepository;
import com.heartquiz.api.user.entity.User;
import com.heartquiz.api.user.repo.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SessionService {
    private final UserRepository userRepository;
    private final AnswerRepository answerRepository;
    private final SessionRepository sessionRepository;

    @Transactional
    public SessionDtos.CreateSessionResponse create(Long userId, SessionDtos.CreateSessionRequest req) {
        Session s = Session.builder()
                .sessionId(UUID.randomUUID().toString())
                .creatorUserId(userId)
                .situationText(req.getSituationText())
                .status(Session.Status.DRAFT) // 초기 상태는 DRAFT
                .createAt(Instant.now())
                .build();

        Session saved = sessionRepository.save(s);

        return new SessionDtos.CreateSessionResponse(
                saved.getId(),
                saved.getStatus().name()
        );
    }

        // 다른 서비스(Question, Report)에서 세션 조회용으로 사용
    public Session getOrThrow(Long sessionId) {
        return sessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 세션입니다. ID=" + sessionId));
    }

    // 세션 참여자(생성자 A 또는 파트너 B)만 통과. 세션 데이터를 읽거나 바꾸는 API는 모두 이걸 거친다.
    public Session requireParticipant(Long sessionId, Long userId) {
        Session s = getOrThrow(sessionId);
        if (!userId.equals(s.getCreatorUserId()) && !userId.equals(s.getPartnerUserId())) {
            throw new AccessDeniedException("이 세션에 접근할 권한이 없습니다.");
        }
        return s;
    }

    @Transactional(readOnly = true)
    public SessionDtos.ListResponse getMySessions(Long userId) {
        // 내가 만든 세션들 가져오기 (Repository에 메서드 필요)
        List<Session> mySessions = sessionRepository.findAllMySessions(userId);

        List<SessionDtos.SessionItem> items = new ArrayList<>();

        for (Session s : mySessions) {
            String partnerNickname = "상대방"; // 기본값
            Long partnerId = null;
            // ▼▼▼ [수정 2] 상황에 따라 상대방(Partner)이 누구인지 판단
            if (s.getCreatorUserId().equals(userId)) {
                // 상황 A: 내가 만든 방이다 -> 파트너는 '초대받은 사람(Receiver)'
                // (receiverUserId가 getter로 있어야 합니다. 없다면 엔티티 확인!)
                partnerId = s.getPartnerUserId();
            } else {
                // 상황 B: 내가 초대받은 방이다 -> 파트너는 '만든 사람(Creator)'
                partnerId = s.getCreatorUserId();
            }

            // 닉네임 조회
            if (partnerId != null) {
                partnerNickname = userRepository.findById(partnerId)
                        .map(User::getNickname)
                        .orElse("알 수 없음");
            } else {
                // 아직 B가 안 들어온 상태라면? (내가 A인데 receiver가 null일 때)
                // 혹시 모르니 답변 기록에서라도 찾아봄 (안전장치)
                List<Answer> bAnswers = answerRepository.findAllBySessionIdAndRespondentRole(s.getId(), Answer.Role.B);
                if (!bAnswers.isEmpty()) {
                    Long bUserId = bAnswers.get(0).getUserId();
                    partnerNickname = userRepository.findById(bUserId)
                            .map(User::getNickname)
                            .orElse("상대방");
                } else {
                    partnerNickname = "대기중..."; // 아직 아무도 안 들어옴
                }
            }

            items.add(SessionDtos.SessionItem.builder()
                    .sessionId(s.getId())
                    .partnerNickname(partnerNickname) // ★ 찾은 이름 넣기
                    .status(s.getStatus().name())
                    .createdAt(s.getCreateAt().atZone(ZoneId.of("Asia/Seoul")).toLocalDateTime())
                    .build());
        }

        return new SessionDtos.ListResponse(items);
    }
}