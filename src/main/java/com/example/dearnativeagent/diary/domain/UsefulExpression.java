package com.example.dearnativeagent.diary.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class UsefulExpression {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "diary_id", nullable = false)
    private Diary diary;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String expression;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String meaningKo;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String exampleSentence;

    private UsefulExpression(String expression, String meaningKo, String exampleSentence) {
        this.expression = expression;
        this.meaningKo = meaningKo;
        this.exampleSentence = exampleSentence;
    }

    public static UsefulExpression of(String expression, String meaningKo, String exampleSentence) {
        return new UsefulExpression(expression, meaningKo, exampleSentence);
    }

    void setDiary(Diary diary) {
        this.diary = diary;
    }
}
