// src/main/java/com/heartquiz/api/invite/controller/InviteController.java
package com.heartquiz.api.invite.controller;

import com.heartquiz.api.common.ApiResponse;
import com.heartquiz.api.invite.dto.InviteDtos;
import com.heartquiz.api.invite.service.InviteService;
import com.heartquiz.api.session.dto.SessionDtos;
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
            @PathVariable String sessionId,
            @RequestBody SessionDtos.InviteRequest req
    ) {
        // 누가 보내는지(나)는 알 필요 없음 (보안 체크용 정도)
        Long userId = (Long) auth.getPrincipal();

        // 내 ID(userId)가 아니라, 요청에 담긴 '친구 ID(req.getFriendId())'를 넣어야 함!
        return ApiResponse.ok(
                inviteService.createInvite(sessionId, req.getFriendId())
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