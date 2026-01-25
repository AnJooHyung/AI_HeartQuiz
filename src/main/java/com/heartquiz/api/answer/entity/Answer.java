package com.heartquiz.api.answer.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "answers", uniqueConstraints = @UniqueConstraint(name = "uq_answer_role_question", columnNames = {"sessionId", "questionId", "respondentRole"}))
@Getter@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Answer {

    public enum Role {A, B}

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long Id;

    @Column(nullable = false)
    private Long sessionId;

    @Column(nullable = false)
    private Long questionId;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 5)
    private Role respondentRole;

    @Column(nullable = false, length = 2000)
    private String text;

    @Column(nullable = false)
    private Instant createdAt;
}
