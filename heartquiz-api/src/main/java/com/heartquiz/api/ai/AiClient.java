package com.heartquiz.api.ai;

import java.util.List;

public interface AiClient {
    List<String> generateQuestions(String situationText, String emotionTag);
}
