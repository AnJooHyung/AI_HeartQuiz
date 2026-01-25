package com.heartquiz.api.session.entity;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "sessions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Session {

    public enum Status {
        DRAFT,           // A가 상황 입력 중 or 꼬리질문 답변 중
        QUESTIONS_READY, // A 완료 -> AI가 B 질문 생성 완료 (B 답변 대기 중)
        ONGOING,
        COMPLETED        // B 완료 -> 리포트 생성 완료
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String sessionId;

    @Column(nullable = false)
    private Long creatorUserId; // User A의 ID

    @Column(nullable = true)
    private Long partnerUserId;

    @Column(nullable = false, length = 2000)
    private String situationText; // A가 입력한 초기 갈등 상황

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private Status status;

    @Column(nullable = false)
    private Instant createAt;
}