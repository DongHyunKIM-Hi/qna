package com.example.qna.check;

import com.example.qna.dto.CheckResult;
import com.example.qna.exception.BadContentException;
import java.time.Duration;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import reactor.util.function.Tuple2;

// 글을 저장하기 전에 바깥 검사 서버 두 곳(욕설 검사, 광고 검사)에 묻습니다.
@Slf4j
@Component
public class ContentChecker {

    private final WebClient webClient;

    public ContentChecker(@Value("${check-api.base-url}") String baseUrl) {
        this.webClient = WebClient.create(baseUrl);
    }

    public void check(String text) {
        // 아직 보내지 않았습니다. "이렇게 물어보겠다"는 계획(Mono)만 만듭니다.
        Mono<CheckResult> profanity = ask("/lab/check/profanity", text);
        Mono<CheckResult> spam = ask("/lab/check/spam", text);

        // 두 계획을 묶어 함께 보내고, 둘 다 답할 때까지 기다립니다. 2초가 넘으면 더 기다리지 않습니다.
        Tuple2<CheckResult, CheckResult> results = Mono.zip(profanity, spam)
                .timeout(Duration.ofSeconds(2))
                .block();

        throwIfFailed(results.getT1());
        throwIfFailed(results.getT2());
        log.info("[ContentChecker] 두 검사를 모두 통과했습니다");
    }

    private Mono<CheckResult> ask(String path, String text) {
        return webClient.post()
                .uri(path)
                .bodyValue(Map.of("text", text))
                .retrieve()
                .bodyToMono(CheckResult.class);
    }

    private void throwIfFailed(CheckResult result) {
        if (!result.pass()) {
            throw new BadContentException(result.reason());
        }
    }
}
