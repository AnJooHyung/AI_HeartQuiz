package com.heartquiz.api.friend.service;

import com.heartquiz.api.friend.dto.FriendshipDtos;
import com.heartquiz.api.friend.entity.Friendship;
import com.heartquiz.api.friend.repo.FriendshipRepository;
import com.heartquiz.api.user.entity.User;
import com.heartquiz.api.user.repo.UserRepository;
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
    private final UserRepository userRepository;

    // 친구 요청 보내기
    public FriendshipDtos.FriendResponse request(Long fromUserId, Long toUserId) {

        // 1. 나 자신에게 요청하는지 체크
        if (fromUserId.equals(toUserId)) {
            throw new IllegalArgumentException("자기 자신에게 친구 요청은 불가능합니다.");
        }

        // 누가 보냈고 누가 받았는지 명확히 변수에 저장
        Long userA = fromUserId; // 보낸 사람 (Sender)
        Long userB = toUserId;   // 받는 사람 (Receiver)

        // 3. 이미 친구거나 요청을 보낸 적이 있는지 체크
        // (A->B 또는 B->A 둘 다 확인해야 함)
        if (friendshipRepository.existsByUserAAndUserB(userA, userB) ||
                friendshipRepository.existsByUserAAndUserB(userB, userA)) {
            throw new IllegalStateException("이미 친구 요청 또는 친구 관계입니다.");
        }

        // 4. DB에 저장할 '친구 관계' 데이터 생성 (상태는 PENDING: 대기중)
        Friendship friendship = Friendship.builder()
                .userA(userA)
                .userB(userB)
                .status(Friendship.Status.PENDING)
                .build();

        // 5. 저장!
        Friendship saved = friendshipRepository.save(friendship);

        // 6. 결과 반환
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

                    User friend = userRepository.findById(friendId)
                            .orElseThrow(() -> new IllegalStateException("회원 정보를 찾을 수 없습니다."));

                    return new FriendshipDtos.FriendListResponse(
                            f.getId(),
                            friendId,
                            friend.getNickname(),
                            friend.getEmail(),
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
                .map(f -> {
                    // f는 친구 요청 데이터 하나를 의미
                    User sender = userRepository.findById(f.getUserA())
                    .orElseThrow(() -> new IllegalStateException("보낸 사람 정보를 찾을 수 없습니다."));
                    // 찾은 정보를 예쁘게 포장해서(DTO) 내보냅니다.
                    return new FriendshipDtos.FriendRequestResponse(
                            f.getId(),
                            sender.getId(),
                            sender.getNickname(), // 보낸 사람 닉네임 넣기
                            f.getStatus().name()
                    );
                })
                .collect(Collectors.toList()); // 결과를 다시 리스트로 묶음
    }
}
