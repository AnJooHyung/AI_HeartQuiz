// src/main/java/com/heartquiz/api/invite/entity/InviteToken.java
package com.heartquiz.api.invite.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "invite_tokens", indexes = {
        @Index(name = "idx_invite_token", columnList = "token", unique = true)
})
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InviteToken {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 64)
    private String token;

    @Column(nullable = false)
    private String sessionId;

    // B가 join했을 때 저장되는 값(중요!)
    @Column
    private Long joinerUserId;

    @Column(nullable = false)
    private Instant expiresAt;

    @Column(nullable = false)
    private int usedCount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private InviteStatus status;

}