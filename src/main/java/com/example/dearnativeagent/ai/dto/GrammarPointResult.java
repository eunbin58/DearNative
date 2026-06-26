package com.example.dearnativeagent.ai.dto;

public record GrammarPointResult(
        String original,
        String corrected,
        String reasonKo,
        String category
) {
}
