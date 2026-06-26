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
public class GrammarPoint {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "diary_id", nullable = false)
    private Diary diary;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String original;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String corrected;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String reasonKo;

    @Column(nullable = false)
    private String category;

    private GrammarPoint(String original, String corrected, String reasonKo, String category) {
        this.original = original;
        this.corrected = corrected;
        this.reasonKo = reasonKo;
        this.category = category;
    }

    public static GrammarPoint of(String original, String corrected, String reasonKo, String category) {
        return new GrammarPoint(original, corrected, reasonKo, category);
    }

    void setDiary(Diary diary) {
        this.diary = diary;
    }
}
