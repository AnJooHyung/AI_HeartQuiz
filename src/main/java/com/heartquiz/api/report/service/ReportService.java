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
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
    private final AiClient aiClient; // AI Client 주입

    @Transactional
    public ReportDtos.ReportResponse generate(Long sessionId) {
        return reportRepository.findBySessionId(sessionId)
                .map(r -> new ReportDtos.ReportResponse(sessionId, r.getScore(), r.getSummary()))
                .orElseGet(() -> createNew(sessionId));
    }

    private ReportDtos.ReportResponse createNew(Long sessionId) {
        Session s = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("세션이 존재하지 않습니다"));

        // 데이터 수집 (A 답변, B 답변, 질문지)
        List<Answer> aAnswers = answerRepository.findAllBySessionIdAndRespondentRole(sessionId, Answer.Role.A);
        List<Answer> bAnswers = answerRepository.findAllBySessionIdAndRespondentRole(sessionId, Answer.Role.B);
        List<Question> bQuestions = questionRepository.findBySessionIdOrderByOrderNoAsc(sessionId);

        // 아직 답변이 부족하면 거절
        if (aAnswers.isEmpty() || bAnswers.size() < 5) {
            throw new IllegalStateException("A와 B의 답변이 모두 완료되어야 리포트를 생성할 수 있습니다.");
        }

        // AI 요청 데이터 조립
        List<AiRequestDtos.FollowupQaPair> aFollowupQa = aAnswers.stream()
                .map(a -> new AiRequestDtos.FollowupQaPair("꼬리질문", a.getText()))
                .collect(Collectors.toList());

        List<String> bQuestionTexts = bQuestions.stream().map(Question::getText).collect(Collectors.toList());
        List<String> bAnswerTexts = bAnswers.stream().map(Answer::getText).collect(Collectors.toList());

        AiRequestDtos.ReportRequest req = AiRequestDtos.ReportRequest.builder()
                .sessionId(String.valueOf(sessionId))
                .aSituationText(s.getSituationText())
                .aFollowupQa(aFollowupQa)
                .bQuestions(bQuestionTexts)
                .bAnswers(bAnswerTexts)
                .build();

        // AI 호출
        AiResponseDtos.ReportResponse aiResp = aiClient.generateReport(req);

        // AI 응답을텍스트  포맷으로 변환 (DB 저장용)
        String formattedSummary = formatReport(aiResp);

        // DB 저장
        int score = 85; // 점수는 AI가 안 주므로 일단 고정값 혹은 로직 추가 필요
        Report r = reportRepository.save(Report.builder()
                .sessionId(sessionId)
                .score(score)
                .summary(formattedSummary)
                .createAt(Instant.now())
                .build());

        s.setStatus(Session.Status.COMPLETED);
        sessionRepository.save(s);

        return new ReportDtos.ReportResponse(sessionId, r.getScore(), r.getSummary());
    }

    // AI JSON 응답을 보기 좋은 줄글로 변환하는 헬퍼 함수
    private String formatReport(AiResponseDtos.ReportResponse resp) {
        StringBuilder sb = new StringBuilder();
        sb.append("[요약]\n").append(resp.getSummary()).append("\n\n");

        sb.append("[A의 감정]\n").append(String.join(", ", resp.getAEmotions())).append("\n\n");
        sb.append("[B의 감정]\n").append(String.join(", ", resp.getBEmotions())).append("\n\n");

        sb.append("[오해의 포인트]\n");
        for (String m : resp.getMisunderstandings()) sb.append("- ").append(m).append("\n");
        sb.append("\n");

        sb.append("[대화 꿀팁]\n");
        for (String tip : resp.getConversationTips()) sb.append("- ").append(tip).append("\n");

        return sb.toString();
    }

    public ReportDtos.ReportResponse get(Long sessionId) {
        Report r = reportRepository.findBySessionId(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("리포트가 아직 생성되지 않았습니다."));
        return new ReportDtos.ReportResponse(sessionId, r.getScore(), r.getSummary());
    }
}
