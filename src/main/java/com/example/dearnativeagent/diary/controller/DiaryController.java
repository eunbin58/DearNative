package com.example.dearnativeagent.diary.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

import com.example.dearnativeagent.diary.domain.Diary;
import com.example.dearnativeagent.diary.dto.DiaryAnalyzeRequest;
import com.example.dearnativeagent.diary.dto.DiaryAnalyzeResponse;
import com.example.dearnativeagent.diary.service.DiaryService;
import com.example.dearnativeagent.global.security.CustomUserDetails;
import com.example.dearnativeagent.web.dto.DiaryCreateRequest;
import com.example.dearnativeagent.web.dto.DiaryUpdateRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class DiaryController {

    // Controller는 URL과 화면을 연결하고, 실제 일기 처리 로직은 DiaryService에 맡긴다.
    // 이렇게 나누면 화면 흐름과 비즈니스 로직을 따로 읽을 수 있다.
    private final DiaryService diaryService;

    @GetMapping("/")
    public String home() {
        // 첫 화면 접근 시 일기 목록으로 보낸다.
        // /diaries는 인증이 필요하므로 로그인하지 않았다면 Security가 /login으로 보낸다.
        return "redirect:/diaries";
    }

    @GetMapping("/diaries")
    public String list(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        // @AuthenticationPrincipal은 Spring Security 세션에 저장된 현재 로그인 사용자를 꺼낸다.
        // Service에는 User를 넘겨서 "내 일기만" 조회하게 한다.
        model.addAttribute("diaries", diaryService.findMyDiaries(userDetails.getUser()));
        return "diaries/list";
    }

    @GetMapping("/diaries/new")
    public String newForm(Model model) {
        // GET 요청은 화면을 보여줄 때 사용한다.
        // 빈 DTO를 Model에 넣어 Thymeleaf form의 th:object와 연결한다.
        model.addAttribute("diaryCreateRequest", new DiaryCreateRequest("", ""));
        return "diaries/new";
    }

    @PostMapping("/diaries")
    public String create(@AuthenticationPrincipal CustomUserDetails userDetails,
                         @Valid @ModelAttribute DiaryCreateRequest request,
                         BindingResult bindingResult) {
        // POST 요청은 사용자가 제출한 데이터를 저장할 때 사용한다.
        // @ModelAttribute는 form input 값을 DTO에 바인딩한다.
        if (bindingResult.hasErrors()) {
            return "diaries/new";
        }

        Diary diary = diaryService.createDiary(request, userDetails.getUser());

        // 저장 후 redirect를 사용하면 새로고침 시 같은 POST가 반복 실행되는 문제를 줄일 수 있다.
        return "redirect:/diaries/" + diary.getId();
    }

    @GetMapping("/diaries/{id}")
    public String detail(@AuthenticationPrincipal CustomUserDetails userDetails,
                         @PathVariable Long id,
                         Model model) {
        // PathVariable의 id와 로그인 User를 함께 Service에 전달한다.
        // Service는 id + user 조건으로 조회하여 본인 일기인지 확인한다.
        model.addAttribute("diary", diaryService.findMyDiary(id, userDetails.getUser()));
        return "diaries/detail";
    }

    @GetMapping("/diaries/{id}/edit")
    public String editForm(@AuthenticationPrincipal CustomUserDetails userDetails,
                           @PathVariable Long id,
                           Model model) {
        // 수정 화면도 먼저 본인 일기인지 확인한 뒤 기존 값을 form에 채운다.
        Diary diary = diaryService.findMyDiary(id, userDetails.getUser());
        model.addAttribute("diary", diary);
        model.addAttribute("diaryUpdateRequest", new DiaryUpdateRequest(diary.getTitle(), diary.getContent()));
        return "diaries/edit";
    }

    @PostMapping("/diaries/{id}/edit")
    public String update(@AuthenticationPrincipal CustomUserDetails userDetails,
                         @PathVariable Long id,
                         @Valid @ModelAttribute DiaryUpdateRequest request,
                         BindingResult bindingResult,
                         Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("diary", diaryService.findMyDiary(id, userDetails.getUser()));
            return "diaries/edit";
        }

        // Controller가 직접 DB를 수정하지 않고 Service를 호출한다.
        // Service에서 본인 일기 확인과 트랜잭션 처리를 담당한다.
        diaryService.updateDiary(id, request, userDetails.getUser());
        return "redirect:/diaries/" + id;
    }

    @PostMapping("/diaries/{id}/delete")
    public String delete(@AuthenticationPrincipal CustomUserDetails userDetails,
                         @PathVariable Long id) {
        // 삭제는 데이터가 바뀌는 작업이므로 POST로 처리한다.
        diaryService.deleteDiary(id, userDetails.getUser());
        return "redirect:/diaries";
    }

    @PostMapping("/diaries/{id}/correct")
    public String correct(@AuthenticationPrincipal CustomUserDetails userDetails,
                          @PathVariable Long id) {
        // AI 문장 교정 버튼을 누르면 이 URL로 POST 요청이 온다.
        // Service가 본인 일기를 조회하고, AI 교정 결과를 correctedContent에 저장한다.
        diaryService.saveCorrectedContent(id, userDetails.getUser());
        return "redirect:/diaries/" + id;
    }

    @ResponseBody
    @PostMapping("/diaries/analyze")
    public ResponseEntity<DiaryAnalyzeResponse> analyzeDiary(@AuthenticationPrincipal CustomUserDetails userDetails,
                                                             @Valid @RequestBody DiaryAnalyzeRequest request) {
        // 기존 JSON API다.
        // @ResponseBody를 사용하면 Thymeleaf 화면 이름이 아니라 JSON 응답을 반환한다.
        return ResponseEntity.ok(diaryService.analyzeDiary(request, userDetails.getUser()));
    }
}
