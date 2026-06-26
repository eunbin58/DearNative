package com.example.dearnativeagent.diary.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.example.dearnativeagent.ai.AiCorrectionService;
import com.example.dearnativeagent.ai.GeminiClient;
import com.example.dearnativeagent.ai.dto.DiaryCorrectionResult;
import com.example.dearnativeagent.ai.dto.GrammarPointResult;
import com.example.dearnativeagent.ai.dto.UsefulExpressionResult;
import com.example.dearnativeagent.diary.domain.Diary;
import com.example.dearnativeagent.diary.domain.GrammarPoint;
import com.example.dearnativeagent.diary.domain.UsefulExpression;
import com.example.dearnativeagent.diary.dto.DiaryAnalyzeRequest;
import com.example.dearnativeagent.diary.dto.DiaryAnalyzeResponse;
import com.example.dearnativeagent.diary.repository.DiaryRepository;
import com.example.dearnativeagent.user.domain.User;
import com.example.dearnativeagent.web.dto.DiaryCreateRequest;
import com.example.dearnativeagent.web.dto.DiaryUpdateRequest;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DiaryService {

    // Service는 Controller에서 받은 요청을 실제 비즈니스 흐름으로 처리한다.
    // DB 접근은 Repository에 위임하고, AI 교정은 AiCorrectionService에 위임한다.
    private final DiaryRepository diaryRepository;
    private final GeminiClient geminiClient;
    private final AiCorrectionService aiCorrectionService;

    @Transactional
    public Diary createDiary(DiaryCreateRequest request, User user) {
        // 일기 작성 흐름:
        // 1. Controller가 form 데이터를 DiaryCreateRequest로 받는다.
        // 2. 현재 로그인한 사용자는 @AuthenticationPrincipal에서 꺼낸 User로 전달된다.
        // 3. 이 Service에서 입력값을 검증하고 Diary 엔티티를 만든다.
        validateTitle(request.title());
        validateText(request.content());

        // Diary.create에서 로그인한 User와 Diary를 연결한다.
        // 이 user_id 덕분에 이후 "내 일기만 조회"가 가능하다.
        return diaryRepository.save(Diary.create(user, request.title(), request.content()));
    }

    @Transactional(readOnly = true)
    public List<Diary> findMyDiaries(User user) {
        // 목록 조회 흐름:
        // 로그인한 User를 조건으로 DB를 조회한다.
        // readOnly=true는 데이터를 변경하지 않는 조회용 트랜잭션임을 나타낸다.
        return diaryRepository.findByUserOrderByCreatedAtDesc(user);
    }

    @Transactional(readOnly = true)
    public Diary findMyDiary(Long diaryId, User user) {
        // 상세 조회, 수정 화면, 삭제, AI 교정 모두 이 메서드를 먼저 거친다.
        // id만으로 조회하지 않고 id + user로 조회하여 본인 일기인지 확인한다.
        return diaryRepository.findByIdAndUser(diaryId, user)
                .orElseThrow(() -> new IllegalArgumentException("Diary not found."));
    }

    @Transactional
    public Diary updateDiary(Long diaryId, DiaryUpdateRequest request, User user) {
        // 수정 흐름:
        // 1. 수정할 제목/내용을 검증한다.
        // 2. findMyDiary로 본인 일기인지 먼저 확인한다.
        // 3. 엔티티 값을 변경하면 트랜잭션 종료 시 JPA가 변경 내용을 DB에 반영한다.
        validateTitle(request.title());
        validateText(request.content());
        Diary diary = findMyDiary(diaryId, user);
        diary.update(request.title(), request.content());
        return diary;
    }

    @Transactional
    public void deleteDiary(Long diaryId, User user) {
        // 삭제 흐름도 먼저 findMyDiary를 호출한다.
        // 이렇게 해야 URL id를 조작해도 다른 사용자의 일기를 삭제할 수 없다.
        Diary diary = findMyDiary(diaryId, user);
        diaryRepository.delete(diary);
    }

    @Transactional
    public Diary saveCorrectedContent(Long diaryId, User user) {
        // AI 교정 흐름:
        // 1. 먼저 로그인 사용자의 일기인지 확인하며 Diary를 조회한다.
        // 2. 원문 content를 AiCorrectionService에 넘겨 교정 문장/이유/추천 표현 전체를 받는다.
        // 3. correctedText, grammarPoints, usefulExpressions를 DB에 함께 저장한다.
        Diary diary = findMyDiary(diaryId, user);
        DiaryCorrectionResult result = aiCorrectionService.correctDiary(diary.getContent());
        diary.updateCorrectionDetails(
                defaultIfBlank(result.correctedText(), diary.getContent()),
                defaultIfBlank(result.naturalVersion(), diary.getContent()),
                defaultIfBlank(result.summaryKo(), ""),
                toGrammarPoints(result.grammarPoints()),
                toUsefulExpressions(result.usefulExpressions())
        );
        return diary;
    }

    @Transactional
    public DiaryAnalyzeResponse analyzeDiary(DiaryAnalyzeRequest request, User user) {
        // 기존 Day 1 JSON API 흐름이다.
        // 화면의 "AI 문장 교정"은 AiCorrectionService를 사용하지만,
        // 이 API는 문법 포인트/추천 표현까지 포함한 GeminiClient 결과를 저장한다.
        validateText(request.getText());

        DiaryCorrectionResult result = geminiClient.correctDiaryText(request.getText());
        Diary diary = Diary.textDiary(
                user,
                defaultIfBlank(result.extractedText(), request.getText()),
                defaultIfBlank(result.correctedText(), request.getText()),
                defaultIfBlank(result.naturalVersion(), request.getText()),
                defaultIfBlank(result.summaryKo(), "No summary.")
        );

        toGrammarPoints(result.grammarPoints()).forEach(diary::addGrammarPoint);
        toUsefulExpressions(result.usefulExpressions()).forEach(diary::addUsefulExpression);

        Diary savedDiary = diaryRepository.save(diary);
        return DiaryAnalyzeResponse.from(savedDiary);
    }

    private void validateText(String text) {
        if (!StringUtils.hasText(text)) {
            throw new IllegalArgumentException("Diary content is required.");
        }
    }

    private void validateTitle(String title) {
        if (!StringUtils.hasText(title)) {
            throw new IllegalArgumentException("Diary title is required.");
        }
    }

    private List<GrammarPoint> toGrammarPoints(List<GrammarPointResult> grammarPoints) {
        // AI 응답의 grammarPoints를 DB 저장용 GrammarPoint 엔티티로 변환한다.
        // grammarPoints에는 "어디가 틀렸는지", "어떻게 고쳤는지", "왜 고쳤는지"가 들어간다.
        return safeGrammarPoints(grammarPoints).stream()
                .map(point -> GrammarPoint.of(
                        defaultIfBlank(point.original(), ""),
                        defaultIfBlank(point.corrected(), ""),
                        defaultIfBlank(point.reasonKo(), ""),
                        defaultIfBlank(point.category(), "general")
                ))
                .toList();
    }

    private List<UsefulExpression> toUsefulExpressions(List<UsefulExpressionResult> usefulExpressions) {
        // AI 응답의 usefulExpressions를 DB 저장용 UsefulExpression 엔티티로 변환한다.
        // 추천 표현, 한국어 뜻, 예문을 상세 화면에서 보여주기 위해 저장한다.
        return safeUsefulExpressions(usefulExpressions).stream()
                .map(expression -> UsefulExpression.of(
                        defaultIfBlank(expression.expression(), ""),
                        defaultIfBlank(expression.meaningKo(), ""),
                        defaultIfBlank(expression.exampleSentence(), "")
                ))
                .toList();
    }

    private List<GrammarPointResult> safeGrammarPoints(List<GrammarPointResult> grammarPoints) {
        // AI 응답에서 목록이 null로 올 수 있으므로 빈 목록으로 바꿔 NullPointerException을 막는다.
        return grammarPoints == null ? List.of() : grammarPoints;
    }

    private List<UsefulExpressionResult> safeUsefulExpressions(List<UsefulExpressionResult> usefulExpressions) {
        return usefulExpressions == null ? List.of() : usefulExpressions;
    }

    private String defaultIfBlank(String value, String defaultValue) {
        // AI 응답 값이 비어 있으면 원문 또는 기본 문구를 사용한다.
        return StringUtils.hasText(value) ? value : defaultValue;
    }
}
