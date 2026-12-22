package com.example.qna.summary;

import org.springframework.resilience.annotation.Retryable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.service.annotation.PostExchange;

// 바깥 요약 서버에 보낼 요청을 적어 둔 인터페이스입니다. 구현 클래스는 스프링이 만듭니다.
public interface SummaryApi {

    // POST /lab/ai/summary 로 질문을 보내고, 돌아온 JSON 을 SummaryResult 로 받습니다.
    // 연결 실패·시간 초과(ResourceAccessException)와 서버 잘못(5xx)이면 0.2초, 0.4초를 쉬고 최대 두 번 더 보냅니다.
    // 우리 요청이 잘못된 4xx 는 다시 보내도 같은 답이므로 다시 보내지 않습니다.
    @Retryable(includes = {ResourceAccessException.class, HttpServerErrorException.class},
            maxRetries = 2, delay = 200, multiplier = 2)
    @PostExchange("/lab/ai/summary")
    SummaryResult summarize(@RequestBody SummaryRequest request);
}
