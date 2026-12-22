package com.example.qna.controller;

import com.example.qna.summary.SummaryRequest;
import com.example.qna.summary.SummaryResult;
import java.util.concurrent.atomic.AtomicInteger;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
}
