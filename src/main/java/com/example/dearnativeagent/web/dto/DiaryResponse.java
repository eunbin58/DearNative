package com.example.dearnativeagent.web.dto;

import java.time.LocalDateTime;

import com.example.dearnativeagent.diary.domain.Diary;

public record DiaryResponse(
        Long id,
        String title,
        String content,
        String correctedContent,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {

    public static DiaryResponse from(Diary diary) {
        return new DiaryResponse(
                diary.getId(),
                diary.getTitle(),
                diary.getContent(),
                diary.getCorrectedContent(),
                diary.getCreatedAt(),
                diary.getUpdatedAt()
        );
    }
}
