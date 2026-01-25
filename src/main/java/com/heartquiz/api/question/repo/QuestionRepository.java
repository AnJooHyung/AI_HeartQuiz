package com.heartquiz.api.question.repo;

import com.heartquiz.api.question.entity.Question;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuestionRepository extends JpaRepository<Question, Long> {
    List<Question> findBySessionIdOrderByOrderNoAsc(Long sessionId);
    long countBySessionId(Long sessionId);
    void deleteBySessionId(Long sessionId);
}
