// src/main/java/com/heartquiz/api/user/repo/UserRepository.java
package com.heartquiz.api.user.repo;

import com.heartquiz.api.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
// 자바 코드를 SQL로 번역해서 DB에서 데이터를 꺼내오는 도구
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email); // email로 유져를 찾겠다.
    Optional<User> findById(Long id);
    List<User> findByNickname(String nickname); // 유저를 찾기 위해
}
