package com.heartquiz.api.answer.service;

import com.heartquiz.api.answer.dto.AnswerDtos;
import com.heartquiz.api.answer.entity.Answer;
import com.heartquiz.api.answer.repo.AnswerRepository;
import com.heartquiz.api.friend.entity.Friendship;
import com.heartquiz.api.friend.repo.FriendshipRepository;
import com.heartquiz.api.question.repo.QuestionRepository;
import com.heartquiz.api.session.entity.Session;
import com.heartquiz.api.session.repo.SessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class AnswerService {
    private final AnswerRepository answerRepository;
    private final SessionRepository sessionRepository;
    private final QuestionRepository questionRepository;
    private final FriendshipRepository friendshipRepository;

    public AnswerDtos.SubmitAnswerResponse submit(Long sessionId, Long userId, AnswerDtos.SubmitAnswerRequest req) {
        Session s = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("세션이 존재하지 않습니다."));

        Answer.Role role = Answer.Role.valueOf(req.getRole());

        if (role == Answer.Role.A && !s.getCreatorUserId().equals(userId)) {
            throw new IllegalArgumentException("A 답변 권한이 없습니다.");
        }
        if (role == Answer.Role.B && s.getCreatorUserId().equals(userId)) {
            throw new IllegalArgumentException("B 답변 권한이 없습니다.");
        }

        if (role == Answer.Role.B) {
            long a = s.getCreatorUserId();
            long b = userId;
            long userA = Math.min(a, b);
            long userB = Math.max(a, b);

            Friendship fr = friendshipRepository.findByUserAAndUserB(userA, userB)
                    .orElseThrow(() -> new IllegalStateException("친구추가가 필요합니다."));

            if (fr.getStatus() != Friendship.Status.ACCEPTED) {
                throw new IllegalStateException("친구추가가 완료되어야 답변할 수 있습니다");
            }
        }
        if (questionRepository.findById(req.getQuestionId()).isEmpty()) {
            throw new IllegalArgumentException("질문이 존재하지 않습니다.");
        }

        Answer saved = answerRepository.save(Answer.builder()
                .sessionId(sessionId)
                .questionId(req.getQuestionId())
                .respondentRole(role)
                .text(req.getText())
                .createdAt(Instant.now())
                .build()
        );

        int answered = (int) answerRepository.countBySessionIdAndRespondentRole(sessionId, role);
        return new AnswerDtos.SubmitAnswerResponse(saved.getId(), answered);
    }
}
