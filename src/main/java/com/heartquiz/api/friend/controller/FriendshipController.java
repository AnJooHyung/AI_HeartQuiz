package com.heartquiz.api.friend.controller;

import com.heartquiz.api.common.ApiResponse;
import com.heartquiz.api.friend.dto.FriendshipDtos;
import com.heartquiz.api.friend.service.FriendshipService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/friends")
public class FriendshipController {

    private final FriendshipService friendshipService;

    @PostMapping("/request")
    public ApiResponse<FriendshipDtos.FriendResponse> requestFriend(
            Authentication auth,
            @RequestBody @Valid FriendshipDtos.FriendRequest req
    ) {
        Long userId = (Long) auth.getPrincipal();
        return ApiResponse.ok(friendshipService.request(userId, req.getFriendUserId()));
    }

    @PostMapping("/{friendshipId}/accept")
    public ApiResponse<Void> acceptFriend(
            Authentication auth,
            @PathVariable Long friendshipId
    ) {
        Long userId = (Long) auth.getPrincipal();
        friendshipService.accept(friendshipId, userId);
        return ApiResponse.ok();
    }

    // 친구 목록 조회
    @GetMapping
    public ApiResponse<List<FriendshipDtos.FriendListResponse>> friends(
            Authentication auth
    ) {
        Long userId = (Long) auth.getPrincipal();
        return ApiResponse.ok(friendshipService.getFriends(userId));
    }

    // 받은 친구 요청 목록 조회
    @GetMapping("/get/requests")
    public ApiResponse<List<FriendshipDtos.FriendRequestResponse>> requests(
            Authentication auth
    ) {
        Long userId = (Long) auth.getPrincipal();
        return ApiResponse.ok(friendshipService.getPendingRequests(userId));
    }
}