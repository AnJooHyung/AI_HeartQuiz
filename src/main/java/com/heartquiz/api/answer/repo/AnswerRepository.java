package com.heartquiz.api.answer.repo;

import com.heartquiz.api.answer.entity.Answer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AnswerRepository extends JpaRepository<Answer, Long> {
    long countBySessionIdAndRespondentRole(Long sessionId, Answer.Role role);
    List<Answer> findAllBySessionIdAndRespondentRole(Long sessionId, Answer.Role role);
    // 이미 답변한 게 있는지 찾아보는 메서드
    Optional<Answer> findBySessionIdAndQuestionIdAndRespondentRole(Long sessionId, Long questionId, Answer.Role role);
}
