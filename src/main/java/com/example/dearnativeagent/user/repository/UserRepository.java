package com.example.dearnativeagent.user.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.dearnativeagent.user.domain.User;

// Repository는 DB에 접근하는 계층이다.
// JpaRepository를 상속하면 기본적인 저장, 조회, 삭제 메서드를 Spring Data JPA가 자동으로 제공한다.
public interface UserRepository extends JpaRepository<User, Long> {

    // Spring Security 로그인 과정에서 email을 기준으로 사용자를 찾을 때 사용한다.
    // Optional은 사용자가 없을 수 있다는 가능성을 코드에 드러내는 타입이다.
    Optional<User> findByEmail(String email);

    // 회원가입 시 이미 가입된 이메일인지 먼저 확인한다.
    boolean existsByEmail(String email);
}
