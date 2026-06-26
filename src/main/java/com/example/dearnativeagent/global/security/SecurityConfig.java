package com.example.dearnativeagent.global.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        // 누구나 접근 가능한 URL이다.
                        // 회원가입/로그인 화면, 헬스 체크, H2 콘솔은 로그인 전에도 열 수 있게 둔다.
                        .requestMatchers("/", "/signup", "/login", "/health", "/h2-console/**").permitAll()

                        // /diaries/** 아래의 일기 기능은 로그인한 사용자만 접근할 수 있다.
                        // Spring Security가 로그인하지 않은 사용자를 /login 화면으로 보낸다.
                        .requestMatchers("/diaries/**").authenticated()

                        // 그 외 URL은 현재 프로젝트 범위에서는 공개로 둔다.
                        .anyRequest().permitAll()
                )
                .formLogin(form -> form
                        // 사용자가 직접 보는 로그인 화면은 AuthController의 GET /login이 담당한다.
                        .loginPage("/login")

                        // POST /login 요청은 Controller가 아니라 Spring Security 필터가 처리한다.
                        // 이메일은 username 파라미터로, 비밀번호는 password 파라미터로 전달된다.
                        .loginProcessingUrl("/login")

                        // 로그인 성공 시 세션이 생성되고, 이후 /diaries로 이동한다.
                        // 세션 기반 로그인은 서버가 로그인 상태를 HttpSession에 저장한다는 의미다.
                        .defaultSuccessUrl("/diaries", true)
                        .failureUrl("/login?error")
                        .permitAll()
                )
                .logout(logout -> logout
                        // POST /logout 요청도 Spring Security가 처리한다.
                        .logoutUrl("/logout")

                        // 로그아웃 후 세션을 무효화하고 로그인 화면으로 돌려보낸다.
                        .logoutSuccessUrl("/login?logout")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                )
                // H2 콘솔은 내부적으로 frame을 사용하므로 sameOrigin을 허용한다.
                // 운영 기능이 아니라 local profile 확인용 편의 설정이다.
                .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))

                // H2 콘솔 POST 요청은 CSRF 토큰을 붙이기 어렵기 때문에 예외로 둔다.
                // 일반 Thymeleaf form에는 여전히 CSRF 토큰을 넣어 보호한다.
                .csrf(csrf -> csrf.ignoringRequestMatchers(new AntPathRequestMatcher("/h2-console/**")));

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        // BCrypt는 같은 비밀번호도 매번 다른 해시로 저장하는 단방향 암호화 방식이다.
        // DB가 유출되어도 원문 비밀번호가 바로 노출되지 않도록 회원가입 시 반드시 사용한다.
        return new BCryptPasswordEncoder();
    }
}
