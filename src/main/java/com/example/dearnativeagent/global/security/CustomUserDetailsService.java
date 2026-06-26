package com.example.dearnativeagent.global.security;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.example.dearnativeagent.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        // Spring Security는 POST /login 요청이 들어오면 이 메서드를 호출한다.
        // 여기서 username은 화면의 name="username" input 값이며, 이 프로젝트에서는 email로 사용한다.
        return userRepository.findByEmail(email)

                // UserDetails는 Spring Security가 이해할 수 있는 로그인 사용자 정보 형식이다.
                // 우리 프로젝트의 User 엔티티를 CustomUserDetails로 감싸서 Security에 전달한다.
                .map(CustomUserDetails::new)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));
    }
}
