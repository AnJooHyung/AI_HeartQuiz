// src/main/java/com/heartquiz/api/user/entity/User.java
package com.heartquiz.api.user.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity // DB데이블 정의
@Table(name = "users", indexes = {
        @Index(name = "idx_users_email", columnList = "email", unique = true)
})
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120, unique = true)
    private String email;

    @Column(nullable = false, length = 200)
    private String passwordHash;

    @Column(nullable = false, length = 40)
    private String nickname;
}
