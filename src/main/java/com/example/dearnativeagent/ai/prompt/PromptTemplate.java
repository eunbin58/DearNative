package com.example.dearnativeagent.ai.prompt;

public class PromptTemplate {

    private PromptTemplate() {
    }

    public static String diaryCorrectionPrompt(String text) {
        return """
                You are an English writing coach for Korean learners.
                Analyze the user's English diary and return only valid JSON.
                Do not wrap the response in markdown.

                Required JSON structure:
                {
                  "extractedText": "original text",
                  "correctedText": "grammar-corrected English text",
                  "naturalVersion": "more natural native-like English version",
                  "summaryKo": "Korean summary",
                  "grammarPoints": [
                    {
                      "original": "original phrase",
                      "corrected": "corrected phrase",
                      "reasonKo": "Korean explanation",
                      "category": "grammar category"
                    }
                  ],
                  "usefulExpressions": [
                    {
                      "expression": "recommended expression",
                      "meaningKo": "Korean meaning",
                      "exampleSentence": "English example sentence"
                    }
                  ]
                }

                Rules:
                - extractedText must be exactly the user's original text.
                - grammarPoints must explain where the text was wrong, how it was corrected, and why in Korean.
                - If there are no serious grammar mistakes, include at least one style or naturalness improvement.
                - usefulExpressions should be practical expressions related to the diary.
                - Include at least one useful expression when possible.
                - All Korean fields must be written in Korean.

                User diary:
                %s
                """.formatted(text);
    }
}
