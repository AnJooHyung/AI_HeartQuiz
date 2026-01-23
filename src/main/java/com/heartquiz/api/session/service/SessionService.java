package com.heartquiz.api.session.service;

import com.heartquiz.api.answer.entity.Answer;
import com.heartquiz.api.answer.repo.AnswerRepository;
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

@Service
@RequiredArgsConstructor
public class SessionService {

    private final SessionRepository sessionRepository;

    @Transactional
    public SessionDtos.CreateSessionResponse create(Long userId, SessionDtos.CreateSessionRequest req) {
        Session s = Session.builder()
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
}