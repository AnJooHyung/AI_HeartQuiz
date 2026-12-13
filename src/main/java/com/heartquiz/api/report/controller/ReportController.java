package com.heartquiz.api.report.controller;

import com.heartquiz.api.common.ApiResponse;
import com.heartquiz.api.report.dto.ReportDtos;
import com.heartquiz.api.report.service.ReportService;
import com.heartquiz.api.session.service.SessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/sessions/{sessionId}/report")
public class ReportController {
    private final ReportService reportService;
    private final SessionService sessionService;

    @PostMapping("/generate")
    public ApiResponse<ReportDtos.ReportResponse> generate(Authentication auth, @PathVariable Long sessionId) {
        sessionService.requireParticipant(sessionId, (Long) auth.getPrincipal());
        return ApiResponse.ok(reportService.generate(sessionId));
    }

    @GetMapping
    public ApiResponse<ReportDtos.ReportResponse> get(Authentication auth, @PathVariable Long sessionId) {
        sessionService.requireParticipant(sessionId, (Long) auth.getPrincipal());
        return ApiResponse.ok(reportService.get(sessionId));
    }

}
