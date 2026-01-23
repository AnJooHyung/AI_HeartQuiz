package com.heartquiz.api.friend.repo;

import com.heartquiz.api.friend.entity.Friendship;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FriendshipRepository extends JpaRepository<Friendship, Long> {
    Optional<Friendship> findByUserAAndUserB(Long userA, Long userB);
}
