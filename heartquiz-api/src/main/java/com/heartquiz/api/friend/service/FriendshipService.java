package com.heartquiz.api.friend.service;

import com.heartquiz.api.friend.dto.FriendshipDtos;
import com.heartquiz.api.friend.entity.Friendship;
import com.heartquiz.api.friend.repo.FriendshipRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class FriendshipService {

    private final FriendshipRepository friendshipRepository;

    public FriendshipDtos.FriendResponse request(Long fromUserId, Long toUserId) {

        if (fromUserId.equals(toUserId)) {
            throw new IllegalArgumentException("자기 자신에게 친구 요청은 불가능합니다.");
        }

        long userA = Math.min(fromUserId, toUserId);
        long userB = Math.max(fromUserId, toUserId);

        if (friendshipRepository.findByUserAAndUserB(userA, userB).isPresent()) {
            throw new IllegalStateException("이미 친구 요청 또는 친구 관계입니다.");
        }

        Friendship friendship = Friendship.builder()
                .userA(userA)
                .userB(userB)
                .status(Friendship.Status.PENDING)
                .build();

        Friendship saved = friendshipRepository.save(friendship);

        return new FriendshipDtos.FriendResponse(
                saved.getId(),
                saved.getStatus().name()
        );
    }

    public void accept(Long friendshipId, Long userId) {
        Friendship friendship = friendshipRepository.findById(friendshipId)
                .orElseThrow(() -> new IllegalArgumentException("친구 요청이 존재하지 않습니다."));

        if (!friendship.getUserB().equals(userId)) {
            throw new IllegalStateException("친구 요청을 수락할 권한이 없습니다.");
        }

        friendship.accept();
    }

    /* 친구 목록 조회 */
    public List<FriendshipDtos.FriendListResponse> getFriends(Long userId) {

        List<Friendship> list =
                friendshipRepository.findByStatusAndUserAOrStatusAndUserB(
                        Friendship.Status.ACCEPTED, userId,
                        Friendship.Status.ACCEPTED, userId
                );

        return list.stream()
                .map(f -> {
                    Long friendId = f.getUserA().equals(userId)
                            ? f.getUserB()
                            : f.getUserA();

                    return new FriendshipDtos.FriendListResponse(
                            f.getId(),
                            friendId,
                            f.getStatus().name()
                    );
                })
                .collect(Collectors.toList());
    }

    /* 받은 친구 요청 목록 조회 */
    public List<FriendshipDtos.FriendRequestResponse> getPendingRequests(Long userId) {

        return friendshipRepository
                .findByStatusAndUserB(Friendship.Status.PENDING, userId)
                .stream()
                .map(f -> new FriendshipDtos.FriendRequestResponse(
                        f.getId(),
                        null,
                        f.getStatus().name()
                ))
                .collect(Collectors.toList());
    }
}
