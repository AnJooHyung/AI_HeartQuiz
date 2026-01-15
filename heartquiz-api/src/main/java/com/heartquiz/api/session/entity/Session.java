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
    public enum Status { // IN_PROGRESS 추가하면 좋을 거 같음, 즉 A가 답변후에 B한테 넘겨주면 그떄 IN_PROGRESS
        DRAFT, QUESTIONS_READY, IN_PROGRESS, COMPLETED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long creatorUserId;

    @Column(nullable = false, length = 2000)
    private String situationText;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status status;

    @Column(nullable = false)
    private Instant createAt;
}
