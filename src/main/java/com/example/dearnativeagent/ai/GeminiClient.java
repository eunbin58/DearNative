package com.example.dearnativeagent.ai;

import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.util.UriComponentsBuilder;

import com.example.dearnativeagent.ai.dto.DiaryCorrectionResult;
import com.example.dearnativeagent.ai.dto.GrammarPointResult;
import com.example.dearnativeagent.ai.dto.UsefulExpressionResult;
import com.example.dearnativeagent.ai.prompt.PromptTemplate;
import com.example.dearnativeagent.global.config.GeminiProperties;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Component
public class GeminiClient {

    private static final Logger log = LoggerFactory.getLogger(GeminiClient.class);

    private static final String GEMINI_GENERATE_CONTENT_URL =
            "https://generativelanguage.googleapis.com/v1beta/models/{model}:generateContent";

    // GeminiProperties는 application.yml의 gemini.api-key, gemini.model 값을 읽는다.
    // API Key를 코드에 직접 쓰면 GitHub에 노출될 수 있으므로 환경변수로 관리한다.
    private final GeminiProperties geminiProperties;
    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    public GeminiClient(GeminiProperties geminiProperties, RestClient.Builder restClientBuilder,
                        ObjectMapper objectMapper) {
        this.geminiProperties = geminiProperties;
        this.restClient = restClientBuilder.build();
        this.objectMapper = objectMapper;
    }

    public DiaryCorrectionResult correctDiaryText(String text) {
        // API Key가 없으면 외부 API를 호출하지 않고 mock 결과를 반환한다.
        // 이 로그가 보이면 IntelliJ Run Configuration 또는 현재 터미널에 GEMINI_API_KEY가 들어오지 않은 상태다.
        if (!StringUtils.hasText(geminiProperties.apiKey())) {
            log.warn("GEMINI_API_KEY is not configured. Using mock AI correction result.");
            return mockResult(text);
        }

        try {
            // Gemini generateContent API는 contents[].parts[].text에 프롬프트를 담아 보낸다.
            // responseMimeType을 application/json으로 지정해 JSON 형태의 교정 결과를 유도한다.
            Map<String, Object> requestBody = Map.of(
                    "contents", List.of(
                            Map.of("parts", List.of(
                                    Map.of("text", PromptTemplate.diaryCorrectionPrompt(text))
                            ))
                    ),
                    "generationConfig", Map.of(
                            "temperature", 0.3,
                            "responseMimeType", "application/json"
                    )
            );

            String responseBody = restClient.post()
                    .uri(geminiUrl())
                    .header("Content-Type", "application/json")
                    .body(requestBody)
                    .retrieve()
                    .body(String.class);

            // Gemini 응답 JSON에서 candidates[0].content.parts[0].text를 꺼낸다.
            // text 안에는 PromptTemplate이 요구한 DiaryCorrectionResult JSON 문자열이 들어와야 한다.
            JsonNode root = objectMapper.readTree(responseBody);
            String content = root.path("candidates").path(0)
                    .path("content").path("parts").path(0)
                    .path("text")
                    .asText();

            if (!StringUtils.hasText(content)) {
                throw new IllegalStateException("Gemini response does not contain candidates[0].content.parts[0].text.");
            }

            return objectMapper.readValue(stripJsonFence(content), DiaryCorrectionResult.class);
        } catch (RestClientResponseException e) {
            // API Key 오류, 모델명 오류, 권한 문제 등 Gemini 서버가 에러 응답을 준 경우다.
            // body를 로그로 남겨야 실제 실패 이유를 확인할 수 있다.
            log.warn("Gemini API request failed. status={}, body={}", e.getStatusCode(), e.getResponseBodyAsString());
            return mockResult(text);
        } catch (Exception e) {
            // 응답 JSON 구조가 예상과 다르거나 파싱에 실패한 경우다.
            log.warn("Gemini API response handling failed. message={}", e.getMessage(), e);
            return mockResult(text);
        }
    }

    private String geminiUrl() {
        return UriComponentsBuilder
                .fromUriString(GEMINI_GENERATE_CONTENT_URL)
                .queryParam("key", geminiProperties.apiKey())
                .buildAndExpand(geminiProperties.model())
                .toUriString();
    }

    private String stripJsonFence(String content) {
        // 모델이 ```json 코드블록으로 감싸서 응답하는 경우를 대비해 감싸는 문자를 제거한다.
        return content
                .replaceFirst("^```json\\s*", "")
                .replaceFirst("^```\\s*", "")
                .replaceFirst("\\s*```$", "")
                .trim();
    }

    private DiaryCorrectionResult mockResult(String text) {
        // Gemini API Key가 없거나 호출에 실패해도 AI 교정 저장 흐름을 확인하기 위한 대체 응답이다.
        return new DiaryCorrectionResult(
                text,
                "Today I went to a cafe and studied English. I was very tired, but I felt good because I did my best.",
                "I went to a cafe today to study English. I was really tired, but I felt proud of myself for doing my best.",
                "카페에서 영어 공부를 했고, 피곤했지만 최선을 다해 뿌듯했다는 내용의 일기입니다.",
                List.of(new GrammarPointResult(
                        "I go to cafe",
                        "I went to a cafe",
                        "과거의 일을 말하고 있으므로 go 대신 went를 사용하고, cafe 앞에는 관사 a가 필요합니다.",
                        "tense/article"
                )),
                List.of(new UsefulExpressionResult(
                        "I felt proud of myself.",
                        "스스로가 뿌듯했다.",
                        "I felt proud of myself for studying even though I was tired."
                ))
        );
    }
}
