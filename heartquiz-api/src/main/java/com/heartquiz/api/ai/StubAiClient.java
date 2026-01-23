package com.heartquiz.api.ai;

import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class StubAiClient implements AiClient {

    @Override
    public List<String> generateQuestions(String situationText, String emotionTag) {
        return List.of(
                "이 상황에서 내가 가장 서운했던 지점은 무엇이었나요?",
                "세상이 내 마음을 알아줬으면 했던 행동/말은 무엇인가요?",
                "내가 놓치고 있을 수도 있는 것이 무엇이라고 생각하나요?",
                "이번 일에서 내가 바라는 해결 방식(구체적 행동)은 무엇인가요?",
                "다음에 비슷한 상황이 오면 우리는 어떻게 말해주면 좋을까요?"
        );
    }
}
