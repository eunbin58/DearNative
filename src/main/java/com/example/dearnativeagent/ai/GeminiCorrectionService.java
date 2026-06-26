package com.example.dearnativeagent.ai;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.example.dearnativeagent.ai.dto.DiaryCorrectionResult;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class GeminiCorrectionService implements AiCorrectionService {

    // 실제 Gemini HTTP 호출은 GeminiClient가 담당한다.
    // 이 서비스는 DiaryService가 사용할 수 있도록 Gemini 응답을 프로젝트 내부 형식으로 전달한다.
    private final GeminiClient geminiClient;

    @Override
    public DiaryCorrectionResult correctDiary(String originalText) {
        // 원문 텍스트를 Gemini에 보내고, 교정 문장/문법 설명/추천 표현을 모두 포함한 결과를 받는다.
        // API Key가 없거나 quota 문제가 있으면 GeminiClient가 mock 결과를 반환한다.
        return geminiClient.correctDiaryText(originalText);
    }

    @Override
    public String correct(String originalText) {
        DiaryCorrectionResult result = correctDiary(originalText);

        // API 응답에서 가장 직접적인 교정 결과인 correctedText를 우선 사용한다.
        if (StringUtils.hasText(result.correctedText())) {
            return result.correctedText();
        }

        // correctedText가 비어 있으면 자연스러운 표현 결과를 대체값으로 사용한다.
        if (StringUtils.hasText(result.naturalVersion())) {
            return result.naturalVersion();
        }

        // 어떤 결과도 없으면 원문을 그대로 반환해 화면 흐름이 끊기지 않게 한다.
        return originalText;
    }
}
