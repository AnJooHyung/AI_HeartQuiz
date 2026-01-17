package com.heartquiz.api.friend.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "friendships", uniqueConstraints = @UniqueConstraint(name = "uq_friend_pair", columnNames = {"userA", "userB"}))
@Getter@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Friendship {

    @Id@GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userA;

    @Column(nullable = false)
    private Long userB;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status status;

    public enum Status {PENDING, ACCEPTED}

    public void accept() {
        this.status = Status.ACCEPTED;
    }
}
