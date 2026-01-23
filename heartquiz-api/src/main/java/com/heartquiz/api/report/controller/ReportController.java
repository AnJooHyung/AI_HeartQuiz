package com.heartquiz.api.report.controller;

import com.heartquiz.api.common.ApiResponse;
import com.heartquiz.api.report.dto.ReportDtos;
import com.heartquiz.api.report.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/sessions/{sessionId}/report")
public class ReportController {
    private final ReportService reportService;

    @PostMapping("/generate")
    public ApiResponse<ReportDtos.ReportResponse> generate(@PathVariable Long sessionId) {
        return ApiResponse.ok(reportService.generate(sessionId));
    }

    @GetMapping
    public ApiResponse<ReportDtos.ReportResponse> get(@PathVariable Long sessionId) {
        return ApiResponse.ok(reportService.get(sessionId));
    }

}
