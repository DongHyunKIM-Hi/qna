package com.example.qna.live;

import com.example.qna.dto.AnswerResponse;
import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

// 새 답변을 기다리는 손님들의 연결을 질문 번호별로 모아 둡니다.
@Slf4j
@Component
public class AnswerStreams {

    private final Map<Long, Set<SseEmitter>> rooms = new ConcurrentHashMap<>();

    // 연결 하나를 만들어 그 질문의 방에 넣습니다. 연결이 끝나면 방에서 뺍니다.
    public SseEmitter open(Long questionId) {
        SseEmitter emitter = new SseEmitter();
        Set<SseEmitter> room = rooms.computeIfAbsent(questionId, id -> ConcurrentHashMap.newKeySet());
        room.add(emitter);
        emitter.onCompletion(() -> {
            room.remove(emitter);
            log.info("[AnswerStreams] 질문 {} 연결이 끝났습니다. 남은 연결 {}개", questionId, room.size());
        });
        log.info("[AnswerStreams] 질문 {} 연결이 열렸습니다. 연결 {}개", questionId, room.size());
        // 첫 줄을 바로 보내야 브라우저가 연결된 것을 압니다. 끊기면 3초 뒤에 다시 붙으라는 말도 함께 전합니다.
        send(emitter, SseEmitter.event().reconnectTime(3000));
        return emitter;
    }

    // 그 질문을 보고 있는 손님 모두에게 보냅니다.
    public void sendToAll(Long questionId, AnswerResponse answer) {
        Set<SseEmitter> room = rooms.getOrDefault(questionId, Set.of());
        log.info("[AnswerStreams] 질문 {} 의 새 답변을 연결 {}개에 보냅니다", questionId, room.size());
        room.forEach(emitter -> send(emitter, answer));
    }

    // 답변 번호를 id 로 함께 보냅니다. 브라우저는 마지막으로 받은 id 를 기억해 둡니다.
    public void send(SseEmitter emitter, AnswerResponse answer) {
        send(emitter, SseEmitter.event().id(String.valueOf(answer.id())).name("answer").data(answer));
    }

    private void send(SseEmitter emitter, SseEmitter.SseEventBuilder event) {
        try {
            emitter.send(event);
        } catch (IOException | IllegalStateException e) {
            // 손님이 이미 떠난 연결입니다. 다른 손님에게는 계속 보내야 하므로 예외를 밖으로 던지지 않습니다.
            log.info("[AnswerStreams] 보내지 못했습니다. 손님이 떠난 연결입니다");
        }
    }
}
