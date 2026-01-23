package com.heartquiz.api.report.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "reports", uniqueConstraints = @UniqueConstraint(name = "uq_report_session", columnNames = {"sessionId"}))
@Getter@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Report {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Long sessionId;

    @Column(nullable = false)
    private int score;

    @Column(nullable = false, length = 2000)
    private String summary;

    @Column(nullable = false)
    private Instant createAt;
}
