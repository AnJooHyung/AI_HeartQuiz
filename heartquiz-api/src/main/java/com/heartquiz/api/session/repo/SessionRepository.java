package com.heartquiz.api.session.repo;

import com.heartquiz.api.session.entity.Session;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SessionRepository extends JpaRepository<Session, Long> {
}