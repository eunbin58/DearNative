package com.example.dearnativeagent.diary.dto;

import com.example.dearnativeagent.diary.domain.GrammarPoint;

public record GrammarPointDto(
        String original,
        String corrected,
        String reasonKo,
        String category
) {

    public static GrammarPointDto from(GrammarPoint grammarPoint) {
        return new GrammarPointDto(
                grammarPoint.getOriginal(),
                grammarPoint.getCorrected(),
                grammarPoint.getReasonKo(),
                grammarPoint.getCategory()
        );
    }
}
