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
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class AnswerService {
    private final AnswerRepository answerRepository;
    private final SessionRepository sessionRepository;
    private final QuestionRepository questionRepository;
    private final FriendshipRepository friendshipRepository;


    @Transactional
    public void submitAll(Long sessionId, Long userId, AnswerDtos.SubmitAnswersRequest req) {
        // 리스트 안에 있는 답변들을 하나씩 꺼내서 저장
        for (AnswerDtos.SubmitAnswerRequest answerReq : req.getAnswers()) {
            submit(sessionId, userId, answerReq);
        }
    }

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
        // 파트너가 이미 정해졌다면 그 사람만 B로 답할 수 있다. (다른 친구가 B 답변을 덮어쓰는 것 방지)
        if (role == Answer.Role.B && s.getPartnerUserId() != null && !s.getPartnerUserId().equals(userId)) {
            throw new AccessDeniedException("이 세션의 상대방만 답변할 수 있습니다.");
        }

        if (role == Answer.Role.B) {
            long creatorId = s.getCreatorUserId(); // A
            long respondentId = userId;            // B

            Session session = sessionRepository.findById(sessionId)
                    .orElseThrow(() -> new IllegalArgumentException("세션 없음"));

            // 아직 상대방 등록이 안 되어 있다면 지금 등록!
            if (session.getPartnerUserId() == null) {
                session.setPartnerUserId(userId);
                sessionRepository.save(session);
            }

            // [수정] 순서 상관없이 A->B 또는 B->A 둘 다 찾아보기!
            Friendship fr = friendshipRepository.findByUserAAndUserB(creatorId, respondentId)
                    .or(() -> friendshipRepository.findByUserAAndUserB(respondentId, creatorId))
                    .orElseThrow(() -> new IllegalStateException("친구추가가 필요합니다."));

            if (fr.getStatus() != Friendship.Status.ACCEPTED) {
                throw new IllegalStateException("친구추가가 완료되어야 답변할 수 있습니다");
            }
        }
        if (questionRepository.findById(req.getQuestionId()).isEmpty()) {
            throw new IllegalArgumentException("질문이 존재하지 않습니다.");
        }

        Answer save = answerRepository.findBySessionIdAndQuestionIdAndRespondentRole(sessionId, req.getQuestionId(), role)
                .orElseGet(() -> Answer.builder()
                        .sessionId(sessionId)
                        .questionId(req.getQuestionId())
                        .respondentRole(role)
                        .createdAt(Instant.now())
                        .build());

        // [수정] 내용 업데이트
        save.setText(req.getText());
        save.setUserId(userId); // 사용자 ID도 확실하게 업데이트

        // 저장 (ID가 있으면 Update, 없으면 Insert가 자동으로 됨)
        Answer saved = answerRepository.save(save);

        int answered = (int) answerRepository.countBySessionIdAndRespondentRole(sessionId, role);
        return new AnswerDtos.SubmitAnswerResponse(saved.getId(), answered);
    }
}
