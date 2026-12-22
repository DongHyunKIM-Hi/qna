package com.example.qna.live;

import com.example.qna.event.AnswerCreatedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.annotation.RedisListener;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;
import tools.jackson.databind.ObjectMapper;

// 답변이 달린 서버와 손님이 붙어 있는 서버가 다를 수 있습니다. 그래서 Redis 의 채널을 거쳐 모든 서버에 알립니다.
@Component
@RequiredArgsConstructor
public class AnswerListener {

    private static final String CHANNEL = "answers";

    private final AnswerStreams answerStreams;
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    // 답변이 DB 에 커밋된 뒤에 부릅니다. 내 손님에게 바로 보내지 않고, 채널에 한 번만 외칩니다.
    @TransactionalEventListener
    public void publish(AnswerCreatedEvent event) {
        redisTemplate.convertAndSend(CHANNEL, objectMapper.writeValueAsString(event));
    }

    // 채널에서 들은 답변을 이 서버에 붙어 있는 손님들에게 보냅니다. 외친 서버도 똑같이 듣습니다.
    @RedisListener(topic = CHANNEL, consumes = "application/json")
    public void receive(AnswerCreatedEvent event) {
        answerStreams.sendToAll(event.questionId(), event.answer());
    }
}
