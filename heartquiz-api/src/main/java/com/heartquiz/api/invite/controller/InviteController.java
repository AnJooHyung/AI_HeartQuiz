// src/main/java/com/heartquiz/api/invite/controller/InviteController.java
package com.heartquiz.api.invite.controller;

import com.heartquiz.api.common.ApiResponse;
import com.heartquiz.api.invite.dto.InviteDtos;
import com.heartquiz.api.invite.service.InviteService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class InviteController {

    private final InviteService inviteService;

    @PostMapping("/api/sessions/{sessionId}/invites")
    public ApiResponse<InviteDtos.CreateInviteResponse> create(
            Authentication auth,
            @PathVariable Long sessionId
    ) {
        Long userId = (Long) auth.getPrincipal();
        return ApiResponse.ok(
                inviteService.createInvite(sessionId, userId)
        );
    }

    @GetMapping("/api/invites/{token}")
    public ApiResponse<InviteDtos.ValidateInviteResponse> validate(
            @PathVariable String token
    ) {
        return ApiResponse.ok(inviteService.validate(token));
    }

    @PostMapping("/api/invites/{token}/join")
    public ApiResponse<InviteDtos.JoinResponse> join(
            Authentication auth,
            @PathVariable String token
    ) {
        Long userId = (Long) auth.getPrincipal();
        return ApiResponse.ok(inviteService.join(token, userId));
    }

    @PostMapping("/api/invites/{token}/approve")
    public ApiResponse<InviteDtos.ApproveJoinResponse> approveJoin(
            @PathVariable String token,
            Authentication auth
    ) {
        Long approverUserId = (Long) auth.getPrincipal();
        return ApiResponse.ok(
                inviteService.approveJoin(token, approverUserId)
        );
    }
}
