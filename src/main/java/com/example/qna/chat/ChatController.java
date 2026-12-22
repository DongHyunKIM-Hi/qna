package com.example.qna.chat;

import com.example.qna.service.AuthService;
import java.security.Principal;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.annotation.RedisListener;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import tools.jackson.databind.ObjectMapper;

// 질문마다 있는 대화방입니다. 말은 저장하지 않고 지금 방에 있는 사람에게만 전합니다.
@Controller
@RequiredArgsConstructor
public class ChatController {

    private static final String CHANNEL = "chat";

    private final AuthService authService;
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;
    private final SimpMessagingTemplate messagingTemplate;

    // 브라우저가 /app/questions/1/chat 으로 보낸 말이 여기로 옵니다. 모든 서버가 듣도록 Redis 채널에 외칩니다.
    @MessageMapping("/questions/{questionId}/chat")
    public void say(@DestinationVariable Long questionId, @Payload ChatRequest request, Principal user) {
        String sender = authService.findMember(Long.valueOf(user.getName())).getNickname();
        ChatMessage message = new ChatMessage(questionId, sender, request.text());
        redisTemplate.convertAndSend(CHANNEL, objectMapper.writeValueAsString(message));
    }

    // 채널에서 들은 말을 이 서버에 붙어 있는, 그 방을 구독한 사람들에게 나눠 줍니다.
    @RedisListener(topic = CHANNEL, consumes = "application/json")
    public void receive(ChatMessage message) {
        messagingTemplate.convertAndSend("/topic/questions/" + message.questionId() + "/chat", message);
    }
}
