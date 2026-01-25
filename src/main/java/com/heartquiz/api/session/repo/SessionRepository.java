package com.heartquiz.api.session.repo;

import com.heartquiz.api.session.entity.Session;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SessionRepository extends JpaRepository<Session, Long> {
    Optional<Session> findBysessionId(String sessionId);
    List<Session> findAllByCreatorUserIdOrderByCreateAtDesc(Long creatorUserId);
}