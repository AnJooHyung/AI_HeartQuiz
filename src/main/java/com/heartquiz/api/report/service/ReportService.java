package com.heartquiz.api.report.service;

import com.heartquiz.api.ai.client.AiClient;
import com.heartquiz.api.ai.dto.AiRequestDtos;
import com.heartquiz.api.ai.dto.AiResponseDtos;
import com.heartquiz.api.answer.entity.Answer;
import com.heartquiz.api.answer.repo.AnswerRepository;
import com.heartquiz.api.question.entity.Question;
import com.heartquiz.api.question.repo.QuestionRepository;
import com.heartquiz.api.report.dto.ReportDtos;
import com.heartquiz.api.report.entity.Report;
import com.heartquiz.api.report.repo.ReportRepository;
import com.heartquiz.api.session.entity.Session;
import com.heartquiz.api.session.repo.SessionRepository;
import com.heartquiz.api.user.entity.User;
import com.heartquiz.api.user.repo.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReportService {
    private final ReportRepository reportRepository;
    private final SessionRepository sessionRepository;
    private final AnswerRepository answerRepository;
    private final QuestionRepository questionRepository;
    private final UserRepository userRepository;
    private final AiClient aiClient;
    private final ObjectMapper objectMapper; // JSON 변환기

    @Transactional
    public ReportDtos.ReportResponse generate(Long sessionId) {
        // 이미 생성된 리포트가 있으면 DB에서 꺼내서 DTO로 변환하여 반환
        return reportRepository.findBySessionId(sessionId)
                .map(this::convertEntityToDto)
                .orElseGet(() -> createNew(sessionId));
    }

    private ReportDtos.ReportResponse createNew(Long sessionId) {
        Session s = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("세션이 존재하지 않습니다"));

        // 데이터 수집
        List<Answer> aAnswers = answerRepository.findAllBySessionIdAndRespondentRole(sessionId, Answer.Role.A);
        List<Answer> bAnswers = answerRepository.findAllBySessionIdAndRespondentRole(sessionId, Answer.Role.B);

        // B 질문 5개 필터링 (숨겨진 A 질문 제외)
        List<Question> bQuestions = questionRepository.findBySessionIdOrderByOrderNoAsc(sessionId)
                .stream()
                .filter(q -> q.getOrderNo() <= 5)
                .collect(Collectors.toList());

        // B 답변 완료 여부 체크
        if (bAnswers.size() < 5) {
            throw new IllegalStateException("B의 답변이 모두 완료되어야 리포트를 생성할 수 있습니다.");
        }

        // A 이름 조회
        String userAName = userRepository.findById(s.getCreatorUserId())
                .map(User::getNickname)
                .orElse("사용자A");

        // B 이름 조회
        String userBName = "상대방";
        if (!bAnswers.isEmpty()) {
            Long bUserId = bAnswers.get(0).getUserId();
            userBName = userRepository.findById(bUserId)
                    .map(User::getNickname)
                    .orElse("상대방");
        }

        // AI 요청 데이터 조립
        List<AiRequestDtos.FollowupQaPair> aFollowupQa = aAnswers.stream()
                .map(a -> new AiRequestDtos.FollowupQaPair("꼬리질문", a.getText()))
                .collect(Collectors.toList());

        List<String> bQuestionTexts = bQuestions.stream().map(Question::getText).collect(Collectors.toList());
        List<String> bAnswerTexts = bAnswers.stream().map(Answer::getText).collect(Collectors.toList());

        AiRequestDtos.ReportRequest req = AiRequestDtos.ReportRequest.builder()
                .sessionId(String.valueOf(sessionId))
                .userAName(userAName)
                .userBName(userBName)
                .aSituationText(s.getSituationText())
                .aFollowupQa(aFollowupQa)
                .bQuestions(bQuestionTexts)
                .bAnswers(bAnswerTexts)
                .build();

        // AI 호출
        AiResponseDtos.ReportResponse aiResp = aiClient.generateReport(req);

        // [핵심] AI 응답을 DTO로 매핑 (JSON 구조 유지)
        ReportDtos.ReportResponse responseDto = ReportDtos.ReportResponse.builder()
                .session_id(sessionId)
                .score(85) // 점수는 임시 고정값
                .a_thought(aiResp.getASummary())
                .b_thought(aiResp.getBSummary())
                .mediation_title(aiResp.getAiMessage())
                .a_detail_for_b(aiResp.getAViewForB())
                .b_detail_for_a(aiResp.getBViewForA())
                .conversation_tips(aiResp.getConversationTips())
                .user_a_name(userAName)
                .user_b_name(userBName)
                .build();

        // [핵심] DTO를 JSON 문자열로 변환하여 DB에 저장
        try {
            String jsonSummary = objectMapper.writeValueAsString(responseDto);

            reportRepository.save(Report.builder()
                    .sessionId(sessionId)
                    .score(85)
                    .summary(jsonSummary) // ★ 줄글 대신 JSON 저장
                    .createAt(Instant.now())
                    .build());

            s.setStatus(Session.Status.COMPLETED);
            sessionRepository.save(s);

        } catch (Exception e) {
            throw new RuntimeException("리포트 데이터 저장 중 오류가 발생했습니다.", e);
        }

        return responseDto;
    }

    public ReportDtos.ReportResponse get(Long sessionId) {
        return reportRepository.findBySessionId(sessionId)
                .map(this::convertEntityToDto)
                .orElseThrow(() -> new IllegalArgumentException("리포트가 아직 생성되지 않았습니다."));
    }

    // [추가] DB에 저장된 JSON 문자열을 DTO 객체로 변환하는 헬퍼 함수
    private ReportDtos.ReportResponse convertEntityToDto(Report report) {
        try {
            // summary 컬럼에 저장된 JSON을 파싱하여 객체로 복원
            return objectMapper.readValue(report.getSummary(), ReportDtos.ReportResponse.class);
        } catch (Exception e) {
            // 예전 데이터(줄글)가 남아있거나 파싱 실패 시 방어 코드
            return ReportDtos.ReportResponse.builder()
                    .session_id(report.getSessionId())
                    .score(report.getScore())
                    .mediation_title("데이터 형식이 변경되어 내용을 불러올 수 없습니다.")
                    .build();
        }
    }
}