package com.heartquiz.api.chat.service;

import com.heartquiz.api.ai.client.AiClient;
import com.heartquiz.api.ai.dto.AiRequestDtos;
import com.heartquiz.api.ai.dto.AiResponseDtos;
import com.heartquiz.api.chat.dto.ChatDtos;
import com.heartquiz.api.user.entity.User;
import com.heartquiz.api.user.repo.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ChatService {

    private final AiClient aiClient;
    private final UserRepository userRepository;

    public ChatDtos.FollowupResponse generateFollowup(Long sessionId, Long userId, ChatDtos.FollowupRequest req) {

        String userAName = "상대방";
        try {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new IllegalArgumentException("사용자를 찾을 수 없습니다."));
            userAName = user.getNickname();
        } catch (Exception e) {
            System.out.println("유저 조회 실패: " + e.getMessage());
        }

        // 프론트엔드 대화 기록(객체) -> AI용 문자열 리스트("Q: ...", "A: ...")로 변환
        List<AiRequestDtos.FollowupQaPair> history = new ArrayList<>();

        if (req.getExistingQa() != null) {
            for (ChatDtos.QAPair pair : req.getExistingQa()) {
                history.add(new AiRequestDtos.FollowupQaPair(pair.getQuestion(), pair.getAnswer()));
            }
        }
        // AI 서버 요청 객체 생성
        AiRequestDtos.FollowupRequest aiReq = AiRequestDtos.FollowupRequest.builder()
                .sessionId(String.valueOf(sessionId))
                .userAId(String.valueOf(userId))
                .userAName(userAName)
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