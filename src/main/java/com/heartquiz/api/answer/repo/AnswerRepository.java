package com.heartquiz.api.answer.repo;

import com.heartquiz.api.answer.entity.Answer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AnswerRepository extends JpaRepository<Answer, Long> {
    long countBySessionIdAndRespondentRole(Long sessionId, Answer.Role role);
    List<Answer> findAllBySessionIdAndRespondentRole(Long sessionId, Answer.Role role);
}
