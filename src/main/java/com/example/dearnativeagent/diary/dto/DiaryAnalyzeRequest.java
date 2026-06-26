package com.example.dearnativeagent.diary.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class DiaryAnalyzeRequest {

    @NotBlank(message = "text must not be blank")
    private String text;
}
