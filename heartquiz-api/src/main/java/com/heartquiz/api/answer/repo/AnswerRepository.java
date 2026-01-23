package com.heartquiz.api.answer.repo;

import com.heartquiz.api.answer.entity.Answer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AnswerRepository extends JpaRepository<Answer, Long> {
    long countBySessionIdAndRespondentRole(Long sessionId, Answer.Role role);
}
