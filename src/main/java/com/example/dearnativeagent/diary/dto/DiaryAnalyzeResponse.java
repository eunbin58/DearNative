package com.example.dearnativeagent.diary.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.example.dearnativeagent.diary.domain.Diary;
import com.example.dearnativeagent.diary.domain.InputType;

public record DiaryAnalyzeResponse(
        Long diaryId,
        InputType inputType,
        String originalImagePath,
        String extractedText,
        String correctedText,
        String naturalVersion,
        String summaryKo,
        List<GrammarPointDto> grammarPoints,
        List<UsefulExpressionDto> usefulExpressions,
        LocalDateTime createdAt
) {

    public static DiaryAnalyzeResponse from(Diary diary) {
        return new DiaryAnalyzeResponse(
                diary.getId(),
                diary.getInputType(),
                diary.getOriginalImagePath(),
                diary.getExtractedText(),
                diary.getCorrectedText(),
                diary.getNaturalVersion(),
                diary.getSummaryKo(),
                diary.getGrammarPoints().stream()
                        .map(GrammarPointDto::from)
                        .toList(),
                diary.getUsefulExpressions().stream()
                        .map(UsefulExpressionDto::from)
                        .toList(),
                diary.getCreatedAt()
        );
    }
}
