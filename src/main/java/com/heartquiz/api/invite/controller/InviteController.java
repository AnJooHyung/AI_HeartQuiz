package com.heartquiz.api.invite.controller;

import com.heartquiz.api.common.ApiResponse;
import com.heartquiz.api.invite.dto.InviteDtos;
import com.heartquiz.api.invite.service.InviteService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class InviteController {


    private final InviteService inviteService;

    @PostMapping("/api/sessions/{sessionId}/invites")
    public ApiResponse<InviteDtos.CreateInviteResponse> create(Authentication auth, @PathVariable Long sessionId) {
        Long userId = (Long) auth.getPrincipal();
        return ApiResponse.ok(inviteService.createInvite(sessionId, userId));
    }

    @GetMapping("/api/invites/{token}")
    public ApiResponse<InviteDtos.ValidateInviteResponse> validate(@PathVariable String token) {
        return ApiResponse.ok(inviteService.validate(token));
    }

    @PostMapping("/api/invites/{token}/join")
    public ApiResponse<InviteDtos.JoinResponse> join(Authentication auth, @PathVariable String token) {
        Long userId = (Long) auth.getPrincipal();
        return ApiResponse.ok(inviteService.join(token, userId));
    }
    /**
     * A(세션 생성자)가 "B join 요청"을 승인한다.
     * 승인 시 Friendship 상태를 ACCEPTED로 변경한다.
     */
    @PostMapping("/api/invites/{token}/approve")
    public ApiResponse<InviteDtos.ApproveJoinResponse> approveJoin(
            @PathVariable String token,
            Authentication auth
    ) {
        Long approverUserId = (Long) auth.getPrincipal(); // A
        return ApiResponse.ok(inviteService.approveJoin(token, approverUserId));
    }


}
