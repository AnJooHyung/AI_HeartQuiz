package com.heartquiz.api.report.service;

import com.heartquiz.api.answer.entity.Answer;
import com.heartquiz.api.answer.repo.AnswerRepository;
import com.heartquiz.api.report.dto.ReportDtos;
import com.heartquiz.api.report.entity.Report;
import com.heartquiz.api.report.repo.ReportRepository;
import com.heartquiz.api.session.entity.Session;
import com.heartquiz.api.session.repo.SessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class ReportService {
    private final ReportRepository reportRepository;
    private final SessionRepository sessionRepository;
    private final AnswerRepository answerRepository;

    public ReportDtos.ReportResponse generate(Long sessionId) {
        return reportRepository.findBySessionId(sessionId)
                .map(r -> new ReportDtos.ReportResponse(sessionId, r.getScore(), r.getSummary()))
                .orElseGet(() -> createNew(sessionId));
    }

    private ReportDtos.ReportResponse createNew(Long sessionId) {
        Session s = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("세션이 존재하지 않습니다"));

        long aCount = answerRepository.countBySessionIdAndRespondentRole(sessionId, Answer.Role.A);
        long bCount = answerRepository.countBySessionIdAndRespondentRole(sessionId, Answer.Role.B);

        if (aCount < 5 || bCount < 5) {
            throw new IllegalStateException("A와 B 모두 5개 답변 완료 후 리포트를 생성할 수 있습니다.");
        }

        int score = 70; // 기본값

        String summary = """
                [요약]
                - 두 분 모두 ‘상대가 내 마음을 알아주길 바람’이라는 공통점이 있어요.
                - 다만 표현 방식(말/행동)에 대한 기대가 달라 오해가 생겼을 가능성이 큽니다.

                [달랐던 지점]
                - A는 ‘상대의 즉각적인 반응’을 중요하게 봤을 수 있어요.
                - B는 ‘시간을 두고 정리하는 방식’을 선호했을 수 있어요.

                [대화 가이드]
                1) “내가 서운했던 건 사실(사건)보다 ‘그때의 감정’이었어. 너는 어떻게 느꼈어?”
                2) “다음에 비슷한 상황이면 어떤 말/행동을 해주면 좋을까?”
                """;
        Report r = reportRepository.save(Report.builder()
                .sessionId(sessionId)
                .score(score)
                .summary(summary)
                .createAt(Instant.now())
                .build());
        s.setStatus(Session.Status.COMPLETED);
        sessionRepository.save(s);

        return new ReportDtos.ReportResponse(sessionId, r.getScore(), r.getSummary());
    }

    public ReportDtos.ReportResponse get(Long sessionId) {
        Report r = reportRepository.findBySessionId(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("리포트가 아직 생성되지 않았습니다."));
        return new ReportDtos.ReportResponse(sessionId, r.getScore(), r.getSummary());

    }
}
