package com.heartquiz.api.session.service;


import com.heartquiz.api.session.dto.SessionDtos;
import com.heartquiz.api.session.entity.Session;
import com.heartquiz.api.session.repo.SessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class SessionService {

    private final SessionRepository sessionRepository;

    public SessionDtos.CreateSessionResponse create(Long userId, SessionDtos.CreateSessionRequest req) {
        Session s = Session.builder()
                .creatorUserId(userId)
                .situationText(req.getSituationText())
                .status(Session.Status.DRAFT)
                .createAt(Instant.now())
                .build();

        Session saved = sessionRepository.save(s);

        return new SessionDtos.CreateSessionResponse(
                saved.getId(),
                saved.getStatus().name()
        );
    }

    public Session getOrThrow(Long sessionId) {
        return sessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("세션이 존재하지 않습니다."));
    }
}
