package com.example.qna.live;

import com.example.qna.dto.AnswerResponse;
import java.io.IOException;
import java.time.Duration;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

// 새 답변을 기다리는 손님들의 연결을 질문 번호별로 모아 둡니다.
@Slf4j
@Component
public class AnswerStreams {

    // 연결 하나를 30분까지 열어 둡니다. 적지 않으면 톰캣이 30초 만에 끝냅니다.
    private static final long TIMEOUT = Duration.ofMinutes(30).toMillis();

    private final Map<Long, Set<SseEmitter>> rooms = new ConcurrentHashMap<>();

    // 연결 하나를 만들어 그 질문의 방에 넣습니다. 연결이 끝나면 방에서 뺍니다.
    public SseEmitter open(Long questionId) {
        SseEmitter emitter = new SseEmitter(TIMEOUT);
        Set<SseEmitter> room = rooms.computeIfAbsent(questionId, id -> ConcurrentHashMap.newKeySet());
        room.add(emitter);
        // 30분이 되면 오류로 끝내지 않고 조용히 닫습니다. 브라우저가 알아서 다시 붙습니다.
        emitter.onTimeout(emitter::complete);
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

    // 15초마다 모든 연결에 빈 말을 겁니다. 조용한 연결을 중간의 Nginx 가 끊지 않게 하고, 떠난 손님을 찾아냅니다.
    @Scheduled(fixedRate = 15, timeUnit = TimeUnit.SECONDS)
    public void sendHeartbeat() {
        rooms.values().forEach(room -> room.forEach(emitter ->
                send(emitter, SseEmitter.event().comment("ping"))));
    }

    // 서버를 끄기 시작하면 열려 있는 연결을 먼저 닫습니다. 닫지 않으면 "처리 중인 요청"으로 보고 30초를 기다립니다.
    @EventListener(ContextClosedEvent.class)
    public void closeAll() {
        rooms.values().forEach(room -> room.forEach(SseEmitter::complete));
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
