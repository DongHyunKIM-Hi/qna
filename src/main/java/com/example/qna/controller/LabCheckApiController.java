package com.example.qna.controller;

import com.example.qna.dto.CheckResult;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// 실습용 "바깥 검사 서버"입니다. 실제로는 다른 회사가 운영하는 서버라고 칩니다.
// 욕설 검사와 광고 검사 모두 답하는 데 1초가 걸립니다.
@Slf4j
@RestController
@RequestMapping("/lab/check")
public class LabCheckApiController {

    @PostMapping("/profanity")
    public CheckResult profanity(@RequestBody Map<String, String> body) {
        return check("욕설 검사", body.get("text"), "바보", "욕설이 들어 있습니다");
    }

    @PostMapping("/spam")
    public CheckResult spam(@RequestBody Map<String, String> body) {
        return check("광고 검사", body.get("text"), "광고", "광고가 들어 있습니다");
    }

    private CheckResult check(String name, String text, String word, String reason) {
        log.info("[LabCheckApi] {} 시작", name);
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
        boolean pass = !text.contains(word);
        log.info("[LabCheckApi] {} 끝 → {}", name, pass ? "통과" : reason);
        return new CheckResult(pass, pass ? null : reason);
    }
}
