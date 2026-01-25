// src/main/java/com/heartquiz/api/invite/repo/InviteTokenRepository.java
package com.heartquiz.api.invite.repo;

import com.heartquiz.api.invite.entity.InviteStatus;
import com.heartquiz.api.invite.entity.InviteToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface InviteTokenRepository extends JpaRepository<InviteToken, Long> {
    Optional<InviteToken> findByToken(String token);
    List<InviteToken> findAllByJoinerUserIdAndStatus(Long joinerUserId, InviteStatus status);

}