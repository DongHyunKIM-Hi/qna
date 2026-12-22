package com.example.qna.controller;

import com.example.qna.draft.DraftPiece;
import com.example.qna.summary.SummaryRequest;
import com.example.qna.summary.SummaryResult;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

// 실습용 "바깥 AI 요약 서버"입니다. 실제로는 다른 회사가 운영하는 서버라고 칩니다.
// 우리가 고칠 수 없는 서버가 느려지거나 멈춘 상황을, 앱을 다시 켜지 않고 만들어 봅니다.
@Slf4j
@RestController
@RequestMapping("/lab/ai")
public class LabAiController {

    // ok: 0.3초 뒤 답함, slow: 10초 뒤 답함, busy: 두 번 거절한 뒤 한 번 답함, down: 늘 거절함
    private volatile String mode = "ok";
    private final AtomicInteger count = new AtomicInteger();

    @PostMapping("/mode/{mode}")
    public String changeMode(@PathVariable String mode) {
        this.mode = mode;
        count.set(0);
        log.info("[요약 서버] 상태를 {} 로 바꿉니다", mode);
        return mode;
    }

    @PostMapping("/summary")
    public ResponseEntity<SummaryResult> summarize(@RequestBody SummaryRequest request) throws InterruptedException {
        int nth = count.incrementAndGet();
        log.info("[요약 서버] {}번째 요청을 받았습니다 ({})", nth, mode);
        if (mode.equals("down") || (mode.equals("busy") && nth % 3 != 0)) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
        }
        Thread.sleep(mode.equals("slow") ? 10_000 : 300);
        return ResponseEntity.ok(new SummaryResult("AI 요약: " + request.title()));
    }

    // 초안을 낱말 하나씩 0.1초마다 보냅니다. 띄어쓰기는 낱말 앞에 붙여 보냅니다. slow 면 1초마다 보내고, down 이면 다섯 낱말만 보낸 뒤 10초 동안 멈춰 있습니다.
    @PostMapping(value = "/draft", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<DraftPiece> writeDraft(@RequestBody SummaryRequest request) {
        String draft = "질문해 주셔서 고맙습니다. 「" + request.title() + "」에 대한 초안입니다. "
                + "먼저 공식 문서에서 기본값을 확인하고, 작은 예제로 실행되는 SQL 을 직접 살펴보세요. "
                + "두 방법의 차이는 언제 데이터를 읽어 오느냐에 있습니다. "
                + "처음에는 필요할 때 읽는 쪽으로 두고, 함께 읽어야 하는 곳만 골라 바꾸는 편이 안전합니다.";
        Flux<DraftPiece> pieces = Flux.fromArray(draft.split("(?= )"))
                .delayElements(Duration.ofMillis(mode.equals("slow") ? 1000 : 100))
                .map(DraftPiece::new);
        if (mode.equals("down")) {
            pieces = pieces.take(5).concatWith(Flux.<DraftPiece>empty().delaySubscription(Duration.ofSeconds(10)));
        }
        return pieces.doOnCancel(() -> log.info("[AI 서버] 듣는 쪽이 떠나서 초안 쓰기를 멈춥니다"));
    }
}
