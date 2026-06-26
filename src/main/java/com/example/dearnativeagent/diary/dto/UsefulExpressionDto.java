package com.example.dearnativeagent.diary.dto;

import com.example.dearnativeagent.diary.domain.UsefulExpression;

public record UsefulExpressionDto(
        String expression,
        String meaningKo,
        String exampleSentence
) {

    public static UsefulExpressionDto from(UsefulExpression usefulExpression) {
        return new UsefulExpressionDto(
                usefulExpression.getExpression(),
                usefulExpression.getMeaningKo(),
                usefulExpression.getExampleSentence()
        );
    }
}
