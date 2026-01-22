package com.heartquiz.api.chat.service;

import com.heartquiz.api.ai.client.AiClient;
import com.heartquiz.api.ai.dto.AiRequestDtos;
import com.heartquiz.api.ai.dto.AiResponseDtos;
import com.heartquiz.api.chat.dto.ChatDtos;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ChatService {

    private final AiClient aiClient;

    public ChatDtos.FollowupResponse generateFollowup(Long sessionId, Long userId, ChatDtos.FollowupRequest req) {

        // 프론트엔드 대화 기록(객체) -> AI용 문자열 리스트("Q: ...", "A: ...")로 변환
        List<String> history = new ArrayList<>();
        if (req.getExistingQa() != null) {
            for (ChatDtos.QAPair pair : req.getExistingQa()) {
                history.add("Q: " + pair.getQuestion());
                history.add("A: " + pair.getAnswer());
            }
        }

        // AI 서버 요청 객체 생성
        AiRequestDtos.FollowupRequest aiReq = AiRequestDtos.FollowupRequest.builder()
                .sessionId(String.valueOf(sessionId))
                .userAId(String.valueOf(userId))
                .situationText(req.getSituationText())
                .historyQna(history)
                .build();

        // AI 호출
        AiResponseDtos.FollowupResponse aiRes = aiClient.generateFollowup(aiReq);

        // 결과 반환
        return ChatDtos.FollowupResponse.builder()
                .question(aiRes.getFollowupQuestion())
                .build();
    }
}