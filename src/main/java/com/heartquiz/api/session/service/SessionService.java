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

    @Transactional(readOnly = true)
    public SessionDtos.ListResponse getMySessions(Long userId) {
        // 내가 만든 세션들 가져오기 (Repository에 메서드 필요)
        List<Session> mySessions = sessionRepository.findAllByCreatorUserIdOrderByCreateAtDesc(userId);

        List<SessionDtos.SessionItem> items = new ArrayList<>();

        for (Session s : mySessions) {
            String partnerNickname = "상대방"; // 기본값

            // 아까 inviteUser에서 저장한 ID가 있는지 확인
            if (s.getPartnerUserId() != null) {
                partnerNickname = userRepository.findById(s.getPartnerUserId())
                        .map(User::getNickname)
                        .orElse("알 수 없음");
            }
            // (혹시 초대 기능 없이 링크로 들어온 경우) 답변 내역에서 찾기
            else {
                List<Answer> bAnswers = answerRepository.findAllBySessionIdAndRespondentRole(s.getId(), Answer.Role.B);
                if (!bAnswers.isEmpty()) {
                    Long bUserId = bAnswers.get(0).getUserId();
                    partnerNickname = userRepository.findById(bUserId)
                            .map(User::getNickname)
                            .orElse("상대방");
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