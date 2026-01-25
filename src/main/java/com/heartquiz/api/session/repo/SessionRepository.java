package com.heartquiz.api.session.repo;

import com.heartquiz.api.session.entity.Session;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SessionRepository extends JpaRepository<Session, Long> {
    Optional<Session> findBysessionId(String sessionId);
    // 내가 만들었거나(creator) OR 내가 초대받았거나(receiver)" 모두 조회 + 최신순 정렬
    @Query("SELECT s FROM Session s WHERE s.creatorUserId = :userId OR s.partnerUserId = :userId ORDER BY s.createAt DESC")
    List<Session> findAllMySessions(@Param("userId") Long userId);
}