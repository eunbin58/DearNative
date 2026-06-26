package com.example.dearnativeagent.ai;

import com.example.dearnativeagent.ai.dto.DiaryCorrectionResult;

public interface AiCorrectionService {

    // AI 교정 결과 전체를 반환한다.
    // correctedText뿐 아니라 "왜 틀렸는지"를 담은 grammarPoints와 추천 표현 usefulExpressions도 함께 사용하기 위함이다.
    DiaryCorrectionResult correctDiary(String originalText);

    // 화면에서 교정 문장만 필요할 때 사용할 수 있는 편의 메서드다.
    // 현재 상세 화면 저장 흐름은 correctDiary를 사용해 상세 분석까지 저장한다.
    String correct(String originalText);
}
