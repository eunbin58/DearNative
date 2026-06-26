package com.example.dearnativeagent.diary.domain;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.example.dearnativeagent.user.domain.User;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Diary {

    // Diary 엔티티는 diary 테이블과 매핑된다.
    // 사용자가 작성한 영어 일기 원문, AI 교정 결과, 문법 설명, 추천 표현을 함께 저장한다.

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 여러 개의 Diary가 한 명의 User에 속하므로 ManyToOne 관계를 사용한다.
    // nullable=false로 두어 일기는 반드시 작성자를 가져야 한다.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private InputType inputType;

    // 지금은 OCR/이미지 업로드를 구현하지 않지만, 기존 Day 1 구조의 확장 지점으로 남겨둔다.
    private String originalImagePath;

    // 화면에서는 content로 다루지만, 기존 분석 API 구조에서는 extractedText라는 이름을 사용한다.
    // 현재 텍스트 일기에서는 사용자가 직접 입력한 원문이 이 필드에 저장된다.
    @Column(columnDefinition = "TEXT", nullable = false)
    private String extractedText;

    // 화면에서는 correctedContent로 다루는 AI 교정 결과 저장 필드다.
    // 아직 교정하지 않은 일기는 null일 수 있다.
    @Column(columnDefinition = "TEXT")
    private String correctedText;

    // 기존 /diaries/analyze API가 사용하는 자연스러운 영어 표현 결과다.
    @Column(columnDefinition = "TEXT", nullable = false)
    private String naturalVersion;

    // 기존 /diaries/analyze API가 사용하는 한국어 요약 결과다.
    @Column(columnDefinition = "TEXT", nullable = false)
    private String summaryKo;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    // AI가 알려준 "어디가 틀렸는지 / 왜 틀렸는지"를 저장한다.
    // Diary가 삭제되면 관련 문법 설명도 함께 삭제된다.
    @OneToMany(mappedBy = "diary", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<GrammarPoint> grammarPoints = new ArrayList<>();

    // AI가 추천한 자연스러운 표현을 저장한다.
    @OneToMany(mappedBy = "diary", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<UsefulExpression> usefulExpressions = new ArrayList<>();

    private Diary(User user, String title, InputType inputType, String originalImagePath, String extractedText,
                  String correctedText, String naturalVersion, String summaryKo) {
        this.user = user;
        this.title = title;
        this.inputType = inputType;
        this.originalImagePath = originalImagePath;
        this.extractedText = extractedText;
        this.correctedText = correctedText;
        this.naturalVersion = naturalVersion;
        this.summaryKo = summaryKo;
    }

    public static Diary textDiary(User user, String extractedText, String correctedText,
                                  String naturalVersion, String summaryKo) {
        // 기존 JSON 분석 API가 저장하는 일기 생성 메서드다.
        return new Diary(user, "AI analysis diary", InputType.TEXT, null, extractedText, correctedText, naturalVersion, summaryKo);
    }

    public static Diary create(User user, String title, String content) {
        // 일반 화면에서 작성한 일기는 로그인한 User와 즉시 연결된다.
        // 이 연결 덕분에 이후 목록/상세/수정/삭제에서 본인 일기만 조회할 수 있다.
        return new Diary(user, title, InputType.TEXT, null, content, null, content, "");
    }

    public void update(String title, String content) {
        // 원문이 바뀌면 기존 AI 교정 설명은 더 이상 현재 원문과 맞지 않을 수 있다.
        // 그래서 수정 시 교정 결과와 분석 목록을 초기화한다.
        this.title = title;
        this.extractedText = content;
        this.naturalVersion = content;
        clearCorrection();
    }

    public void updateCorrection(String correctedContent) {
        // AI 교정 결과 문장만 correctedText 필드에 저장한다.
        this.correctedText = correctedContent;
    }

    public void updateCorrectionDetails(String correctedContent, String naturalVersion, String summaryKo,
                                        List<GrammarPoint> grammarPoints,
                                        List<UsefulExpression> usefulExpressions) {
        // AI 교정 결과 전체를 한 번에 교체한다.
        // 같은 일기를 다시 교정할 수 있으므로 기존 문법 설명/추천 표현은 지우고 새 결과로 채운다.
        this.correctedText = correctedContent;
        this.naturalVersion = naturalVersion;
        this.summaryKo = summaryKo;
        this.grammarPoints.clear();
        this.usefulExpressions.clear();
        grammarPoints.forEach(this::addGrammarPoint);
        usefulExpressions.forEach(this::addUsefulExpression);
    }

    public boolean isOwnedBy(User user) {
        // 보안상 현재 로그인한 사용자가 이 일기의 작성자인지 확인할 때 사용할 수 있다.
        return user != null && this.user != null && this.user.getId().equals(user.getId());
    }

    public String getContent() {
        return extractedText;
    }

    public String getCorrectedContent() {
        return correctedText;
    }

    public void addGrammarPoint(GrammarPoint grammarPoint) {
        grammarPoints.add(grammarPoint);
        grammarPoint.setDiary(this);
    }

    public void addUsefulExpression(UsefulExpression usefulExpression) {
        usefulExpressions.add(usefulExpression);
        usefulExpression.setDiary(this);
    }

    private void clearCorrection() {
        this.correctedText = null;
        this.grammarPoints.clear();
        this.usefulExpressions.clear();
    }

    @PrePersist
    void prePersist() {
        // JPA가 처음 저장하기 직전에 작성 시간과 수정 시간을 자동으로 채운다.
        this.createdAt = LocalDateTime.now();
        this.updatedAt = this.createdAt;
    }

    @PreUpdate
    void preUpdate() {
        // 엔티티가 수정되어 DB에 반영되기 직전에 updatedAt을 현재 시간으로 갱신한다.
        this.updatedAt = LocalDateTime.now();
    }
}
