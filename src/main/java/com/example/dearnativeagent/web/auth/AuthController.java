package com.example.dearnativeagent.web.auth;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import com.example.dearnativeagent.user.service.UserService;
import com.example.dearnativeagent.web.dto.SignupRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class AuthController {

    // Controller는 HTTP 요청과 화면 연결을 담당하고,
    // 실제 회원가입 규칙과 DB 저장은 UserService에 위임한다.
    private final UserService userService;

    @GetMapping("/signup")
    public String signupForm(Model model) {
        // 회원가입 화면에서 th:object로 사용할 빈 DTO를 Model에 담는다.
        // Model은 Controller가 Thymeleaf 화면에 데이터를 전달하는 상자 역할을 한다.
        model.addAttribute("signupRequest", new SignupRequest("", "", ""));
        return "auth/signup";
    }

    @PostMapping("/signup")
    public String signup(@Valid @ModelAttribute SignupRequest request,
                         BindingResult bindingResult,
                         Model model) {
        // 사용자가 form에 입력한 email/password/nickname이 SignupRequest에 담겨 들어온다.
        // @Valid 검증 실패 시 같은 화면을 다시 보여주어 에러 메시지를 표시한다.
        if (bindingResult.hasErrors()) {
            return "auth/signup";
        }

        try {
            // 회원가입 처리는 UserService로 위임한다.
            // 비밀번호 암호화, 이메일 중복 확인, DB 저장은 Service 계층의 책임이다.
            userService.signup(request);
        } catch (IllegalArgumentException e) {
            model.addAttribute("signupError", e.getMessage());
            return "auth/signup";
        }

        // 회원가입 성공 후 새로고침으로 중복 가입이 발생하지 않도록 redirect를 사용한다.
        return "redirect:/login?signup";
    }

    @GetMapping("/login")
    public String login() {
        // GET /login은 로그인 화면을 보여주기만 한다.
        // 실제 POST /login 인증 처리는 SecurityConfig에 설정된 Spring Security 필터가 담당한다.
        return "auth/login";
    }
}
