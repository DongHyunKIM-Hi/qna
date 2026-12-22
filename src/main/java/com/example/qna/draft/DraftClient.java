package com.example.qna.draft;

import com.example.qna.dto.QuestionResponse;
import com.example.qna.summary.SummaryRequest;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;

// 바깥 AI 서버에 초안을 부탁하고, 조각이 만들어지는 대로 하나씩 받습니다.
@Component
public class DraftClient {

    private final WebClient webClient;

    public DraftClient(@Value("${draft-api.base-url}") String baseUrl) {
        this.webClient = WebClient.create(baseUrl);
    }

    // Flux 는 조각이 여러 번에 나뉘어 도착하는 답입니다. 다 모일 때까지 기다리지 않고, 온 것부터 넘깁니다.
    public Flux<DraftPiece> write(QuestionResponse question) {
        return webClient.post()
                .uri("/lab/ai/draft")
                .bodyValue(new SummaryRequest(question.getTitle(), question.getContent()))
                .retrieve()
                .bodyToFlux(DraftPiece.class)
                // 조각과 조각 사이가 5초를 넘으면 AI 서버가 멈춘 것으로 봅니다.
                .timeout(Duration.ofSeconds(5));
    }
}
