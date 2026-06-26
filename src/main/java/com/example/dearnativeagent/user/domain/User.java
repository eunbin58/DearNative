package com.example.dearnativeagent.user.domain;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "users")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class User {

    // User 엔티티는 users 테이블과 매핑된다.
    // 회원가입한 사용자의 로그인 정보와 화면 표시용 닉네임을 저장한다.

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // email은 로그인 ID로 사용되므로 중복 저장을 막는다.
    @Column(nullable = false, unique = true)
    private String email;

    // password에는 원문 비밀번호가 아니라 BCrypt로 암호화된 값이 저장된다.
    @Column(nullable = false)
    private String password;

    // nickname은 화면에서 사용자를 구분해 보여줄 때 사용할 수 있는 이름이다.
    @Column(nullable = false)
    private String nickname;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    private User(String email, String password, String nickname) {
        this.email = email;
        this.password = password;
        this.nickname = nickname;
    }

    public static User create(String email, String encodedPassword, String nickname) {
        // encodedPassword는 이미 UserService에서 BCrypt 암호화가 끝난 값이다.
        return new User(email, encodedPassword, nickname);
    }

    @PrePersist
    void prePersist() {
        // JPA가 처음 저장하기 직전에 가입 시간을 자동으로 채운다.
        this.createdAt = LocalDateTime.now();
    }
}
