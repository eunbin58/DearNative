package com.example.dearnativeagent.ai.dto;

import java.util.List;

public record DiaryCorrectionResult(
        String extractedText,
        String correctedText,
        String naturalVersion,
        String summaryKo,
        List<GrammarPointResult> grammarPoints,
        List<UsefulExpressionResult> usefulExpressions
) {
}
