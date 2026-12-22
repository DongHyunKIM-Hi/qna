package com.example.qna.summary;

import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.service.annotation.PostExchange;

// 바깥 요약 서버에 보낼 요청을 적어 둔 인터페이스입니다. 구현 클래스는 스프링이 만듭니다.
public interface SummaryApi {

    // POST /lab/ai/summary 로 질문을 보내고, 돌아온 JSON 을 SummaryResult 로 받습니다.
    @PostExchange("/lab/ai/summary")
    SummaryResult summarize(@RequestBody SummaryRequest request);
}
