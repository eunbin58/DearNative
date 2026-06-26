package com.example.dearnativeagent.diary.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.dearnativeagent.diary.domain.Diary;
import com.example.dearnativeagent.user.domain.User;

// DiaryRepository는 diary 테이블에 접근하는 DB 계층이다.
public interface DiaryRepository extends JpaRepository<Diary, Long> {

    // 로그인한 사용자의 일기만 최신순으로 조회한다.
    // 목록 화면에서 다른 사용자의 일기가 섞이지 않도록 User 조건을 함께 사용한다.
    List<Diary> findByUserOrderByCreatedAtDesc(User user);

    // 상세/수정/삭제/AI 교정 시 id와 user를 함께 조건으로 조회한다.
    // 단순히 id만으로 조회하면 URL의 id를 바꿔 다른 사용자의 일기에 접근할 위험이 있다.
    Optional<Diary> findByIdAndUser(Long id, User user);
}
