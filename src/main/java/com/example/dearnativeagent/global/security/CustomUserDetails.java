package com.example.dearnativeagent.global.security;

import java.util.Collection;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.example.dearnativeagent.user.domain.User;

public class CustomUserDetails implements UserDetails {

    // Spring Security 세션 안에 저장될 로그인 사용자 정보다.
    // Controller에서는 @AuthenticationPrincipal로 이 객체를 꺼내 현재 User를 알 수 있다.
    private final User user;

    public CustomUserDetails(User user) {
        this.user = user;
    }

    public User getUser() {
        return user;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // ROLE_USER는 일반 로그인 사용자 권한을 의미한다.
        // 현재는 관리자 권한을 나누지 않고 모든 회원에게 같은 권한을 부여한다.
        return List.of(new SimpleGrantedAuthority("ROLE_USER"));
    }

    @Override
    public String getPassword() {
        // Spring Security는 이 암호화된 비밀번호와 로그인 form의 password를 비교한다.
        return user.getPassword();
    }

    @Override
    public String getUsername() {
        // Spring Security에서 username이라고 부르지만, 이 프로젝트에서는 email을 로그인 ID로 사용한다.
        return user.getEmail();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
