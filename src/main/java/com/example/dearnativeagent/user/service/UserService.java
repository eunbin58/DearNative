package com.example.dearnativeagent.user.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.example.dearnativeagent.user.domain.User;
import com.example.dearnativeagent.user.repository.UserRepository;
import com.example.dearnativeagent.web.dto.SignupRequest;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService {

    // Service는 Controller와 Repository 사이에서 비즈니스 규칙을 처리한다.
    // Controller가 직접 DB에 저장하지 않게 하면 검증, 암호화, 중복 확인 흐름을 한 곳에서 관리할 수 있다.
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public User signup(SignupRequest request) {
        // 1. 입력값이 비어 있지 않은지 확인한다.
        validate(request);

        // 2. 같은 이메일로 이미 가입한 사용자가 있는지 확인한다.
        // email은 로그인 ID이므로 중복되면 어떤 사용자로 로그인해야 하는지 모호해진다.
        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("이미 가입된 이메일입니다.");
        }

        // 3. 비밀번호는 원문 그대로 저장하지 않고 BCrypt로 암호화한 뒤 저장한다.
        // 로그인 시 Spring Security가 입력 비밀번호와 암호화된 비밀번호를 비교한다.
        User user = User.create(
                request.email(),
                passwordEncoder.encode(request.password()),
                request.nickname()
        );

        // 4. Repository를 통해 users 테이블에 저장한다.
        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public User getByEmail(String email) {
        // 현재 로그인한 사용자의 이메일을 기준으로 User 엔티티를 조회할 때 사용할 수 있다.
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("사용자를 찾을 수 없습니다."));
    }

    private void validate(SignupRequest request) {
        if (!StringUtils.hasText(request.email())) {
            throw new IllegalArgumentException("이메일을 입력해주세요.");
        }
        if (!StringUtils.hasText(request.password())) {
            throw new IllegalArgumentException("비밀번호를 입력해주세요.");
        }
        if (!StringUtils.hasText(request.nickname())) {
            throw new IllegalArgumentException("닉네임을 입력해주세요.");
        }
    }
}
