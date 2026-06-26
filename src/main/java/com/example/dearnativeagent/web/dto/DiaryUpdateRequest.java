package com.example.dearnativeagent.web.dto;

import jakarta.validation.constraints.NotBlank;

public record DiaryUpdateRequest(
        @NotBlank(message = "제목을 입력해주세요.")
        String title,

        @NotBlank(message = "일기 내용을 입력해주세요.")
        String content
) {
}
