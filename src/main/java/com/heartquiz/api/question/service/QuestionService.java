package com.heartquiz.api.question.service;

import com.heartquiz.api.ai.client.AiClient;
import com.heartquiz.api.ai.dto.AiRequestDtos;
import com.heartquiz.api.ai.dto.AiResponseDtos;
import com.heartquiz.api.answer.entity.Answer;
import com.heartquiz.api.answer.repo.AnswerRepository;
import com.heartquiz.api.question.dto.QuestionDtos;
import com.heartquiz.api.question.entity.Question;
import com.heartquiz.api.question.repo.QuestionRepository;
import com.heartquiz.api.session.entity.Session;
import com.heartquiz.api.session.repo.SessionRepository;
import com.heartquiz.api.user.entity.User;
import com.heartquiz.api.user.repo.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class QuestionService {
    private final AiClient aiClient;
    private final QuestionRepository questionRepository;
    private final SessionRepository sessionRepository;
    private final UserRepository userRepository;
    private final AnswerRepository answerRepository; // A 답변 저장을 위해 필요함

    @Transactional
    public QuestionDtos.QuestionResponse generate(Long userId, QuestionDtos.GenerateRequest req) {

        // 세션을 조회하지 않고, "새로 생성"해서 저장
        Session newSession = Session.builder()
                .sessionId(UUID.randomUUID().toString())
                .creatorUserId(userId)
                .situationText(req.getSituationText())
                .status(Session.Status.QUESTIONS_READY)
                .createAt(Instant.now())
                .build();

        // DB에 저장되면서 진짜 ID(Primary Key)가 생성됩니다.
        Session savedSession = sessionRepository.save(newSession);
        Long realSessionId = savedSession.getId();

        if (req.getFollowupQa() != null) {
            int hiddenOrder = 100; // B에게 안 보이게 100번부터 번호 매김
            for (QuestionDtos.FollowupPairDto qa : req.getFollowupQa()) {
                // (1) 숨겨진 질문 저장
                Question hiddenQ = questionRepository.save(Question.builder()
                        .sessionId(realSessionId)
                        .orderNo(hiddenOrder++)
                        .type(Question.Type.SUBJECTIVE)
                        .text(qa.getQuestion())
                        .build());

                // (2) A의 답변 저장
                answerRepository.save(Answer.builder()
                        .sessionId(realSessionId)
                        .questionId(hiddenQ.getId())
                        .userId(userId)
                        .respondentRole(Answer.Role.A) // 역할 A로 명시
                        .text(qa.getAnswer())
                        .createdAt(Instant.now())
                        .build());
            }
        }

        // 1. A 닉네임 조회
        User userA = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("사용자 A 없음"));
        String nicknameA = userA.getNickname();

        String nicknameB = "상대방";

        if (req.getUserBName() != null && !req.getUserBName().isEmpty()) {
            nicknameB = req.getUserBName();
        }

        // AI에게 보낼 데이터 준비 (DB 조회 대신 req 데이터 사용)
        List<AiRequestDtos.FollowupQaPair> aiPairs = new ArrayList<>();
        if (req.getFollowupQa() != null) {
            aiPairs = req.getFollowupQa().stream()
                    .map(qa -> new AiRequestDtos.FollowupQaPair(qa.getQuestion(), qa.getAnswer()))
                    .collect(Collectors.toList());
        }

        AiRequestDtos.BQuestionsRequest aiReq = AiRequestDtos.BQuestionsRequest.builder()
                .sessionId(String.valueOf(realSessionId))
                .userAId(String.valueOf(userId))
                .userAName(nicknameA)
                .userBName(nicknameB)
                .situationText(req.getSituationText())
                .aFollowupQa(aiPairs)
                .build();

        // AI 호출
        AiResponseDtos.BQuestionsResponse aiResponse = aiClient.generateBQuestions(aiReq);

        List<String> newQuestions = aiResponse.getQuestions();

        if (newQuestions == null || newQuestions.size() < 5) {
            throw new IllegalStateException("AI가 질문을 충분히 생성하지 못했습니다.");
        }

        // 받은 질문 DB에 저장
        // (새 세션이라 삭제할 필요 없지만, 안전을 위해 놔둬도 무방)
        for (int i = 0; i < 5; i++) {
            questionRepository.save(Question.builder()
                    .sessionId(realSessionId)
                    .orderNo(i + 1)
                    .type(Question.Type.SUBJECTIVE)
                    .text(newQuestions.get(i))
                    .build());
        }

        // 세션 상태 업데이트
        savedSession.setStatus(Session.Status.QUESTIONS_READY);
        sessionRepository.save(savedSession);

        return toResponse(realSessionId);
    }

    public QuestionDtos.QuestionResponse get(Long sessionId) {
        return toResponse(sessionId);
    }

    // ▼▼▼ [수정된 부분] QuestionItem 객체 대신 텍스트(String)만 리스트로 만듭니다.
    private QuestionDtos.QuestionResponse toResponse(Long sessionId) {
        List<QuestionDtos.QuestionItem> questionItems = questionRepository.findBySessionIdOrderByOrderNoAsc(sessionId)
                .stream()
                .filter(q -> q.getOrderNo() <= 5) // B에게 보여줄 5개만 필터링!
                .map(q -> QuestionDtos.QuestionItem.builder()
                        .questionId(q.getId())
                        .orderNo(q.getOrderNo())
                        .text(q.getText())
                        .build())
                .collect(Collectors.toList());

        return QuestionDtos.QuestionResponse.builder()
                .sessionId(String.valueOf(sessionId))
                .questions(questionItems) // List<String> 전달
                .build();
    }
}