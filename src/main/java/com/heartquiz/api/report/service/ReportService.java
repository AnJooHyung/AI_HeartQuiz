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
        if (bAnswers.size() < 5) {
            throw new IllegalStateException("B의 답변이 모두 완료되어야 리포트를 생성할 수 있습니다.");
        }

        // A 이름
        String userAName = userRepository.findById(s.getCreatorUserId())
                .map(User::getNickname)
                .orElse("사용자A");

        // B 이름
        String userBName = "상대방";
        if (!bAnswers.isEmpty()) {
            Long bUserId = bAnswers.get(0).getUserID();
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

        sb.append("[상황 요약]\n");
        sb.append("[A가 느낀 상황]\n").append(resp.getASummary()).append("\n");
        sb.append("[B가 느낀 상황]\n").append(resp.getBSummary()).append("\n\n");

        sb.append("[AI 중재 메시지]\n").append(resp.getAiMessage()).append("\n\n");

        sb.append("[서로의 시선 이해하기]\n");
        sb.append("[A에게 보여질 B의 시선]\n").append(resp.getBViewForA()).append("\n");
        sb.append("[B에게 보여질 A의 시선]\n").append(resp.getAViewForB()).append("\n\n");

        sb.append("[대화 팁]\n");
        for (String tip : resp.getConversationTips()) sb.append("- ").append(tip).append("\n");

        return sb.toString();
    }

    public ReportDtos.ReportResponse get(Long sessionId) {
        Report r = reportRepository.findBySessionId(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("리포트가 아직 생성되지 않았습니다."));
        return new ReportDtos.ReportResponse(sessionId, r.getScore(), r.getSummary());
    }
}
