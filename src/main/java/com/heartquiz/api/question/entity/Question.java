package com.heartquiz.api.question.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "questions", indexes = {
        @Index(name = "idx_questions_session", columnList = "sessionId")
})
@Getter@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Question {
    public enum Type {
        SUBJECTIVE
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long sessionId;

    @Column(nullable = false)
    private int orderNo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Type type;

    @Column(nullable = false, length = 1000)
    private String text;
}
