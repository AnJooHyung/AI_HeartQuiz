package com.heartquiz.api.question.service;

import com.heartquiz.api.ai.AiClient;
import com.heartquiz.api.question.dto.QuestionDtos;
import com.heartquiz.api.question.entity.Question;
import com.heartquiz.api.question.repo.QuestionRepository;
import com.heartquiz.api.session.entity.Session;
import com.heartquiz.api.session.repo.SessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class QuestionService {
    private final AiClient aiClient;
    private final QuestionRepository questionRepository;
    private final SessionRepository sessionRepository;

    public QuestionDtos.QuestionResponse generate(Long sessionId, Long requestUserId) {
        Session s = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("세션이 존재하지 않습니다."));

        if (!s.getCreatorUserId().equals(requestUserId)) {
            throw new IllegalArgumentException("질문 생성 권한이 없습니다.");
        }

        // 이미 5개 있으면 그대로 반환
        if (questionRepository.countBySessionId(sessionId) >= 5) {
            return toResponse(sessionId);
        }

        questionRepository.deleteBySessionId(sessionId);

        List<String> texts = aiClient.generateQuestions(s.getSituationText(), null);

        if (texts.size() < 5) {
            throw new IllegalArgumentException("질문 생성 실패 (질문 수 부족)");
        }

        for (int i = 0; i < 5; i++) {
            questionRepository.save(Question.builder()
                    .sessionId(sessionId)
                    .orderNo(i + 1)
                    .type(Question.Type.SUBJECTIVE)
                    .text(texts.get(i))
                    .build());
        }
        s.setStatus(Session.Status.QUESTIONS_READY);
        sessionRepository.save(s);
        return toResponse(sessionId);
    }

    public QuestionDtos.QuestionResponse get(Long sessionId) {
        return toResponse(sessionId);
    }

    private QuestionDtos.QuestionResponse toResponse(Long sessionId) {
        List<QuestionDtos.QuestionItem> items = questionRepository.findBySessionIdOrderByOrderNoAsc(sessionId)
                .stream()
                .map(q -> new QuestionDtos.QuestionItem(q.getId(), q.getOrderNo(), q.getText()))
                .toList();
        return new QuestionDtos.QuestionResponse(sessionId, items);
    }
}
