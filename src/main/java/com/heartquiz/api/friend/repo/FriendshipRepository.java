package com.heartquiz.api.friend.repo;

import com.heartquiz.api.friend.entity.Friendship;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FriendshipRepository extends JpaRepository<Friendship, Long> {
    Optional<Friendship> findByUserAAndUserB(Long userA, Long userB);

    boolean existsByUserAAndUserB(Long userA, Long userB);

    // 친구 목록 조회 (Accepted)
    List<Friendship> findByStatusAndUserAOrStatusAndUserB(
        Friendship.Status status1, Long userA,
        Friendship.Status status2, Long userB
    );

    // 받은 친구 요청 목록 조회 (PENDING)
    List<Friendship> findByStatusAndUserB(
            Friendship.Status status, Long userB
    );
}
