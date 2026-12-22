package com.example.qna.service;

import com.example.qna.dto.QuestionResponse;
import com.example.qna.dto.SummaryResponse;
import com.example.qna.summary.SummaryApi;
import com.example.qna.summary.SummaryRequest;
import com.example.qna.summary.SummaryResult;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class SummaryService {

    private static final int PREVIEW_LENGTH = 40;

    private final SummaryApi summaryApi;

    // 메서드를 부르는 것처럼 보이지만, 실제로는 바깥 요약 서버에 HTTP 요청을 보냅니다.
    // 실패가 이어지면 차단기가 열려, 요약 서버를 부르지 않고 바로 usePreview 로 갑니다.
    @CircuitBreaker(name = "summary", fallbackMethod = "usePreview")
    public SummaryResponse summarize(QuestionResponse question) {
        SummaryResult result = summaryApi.summarize(
                new SummaryRequest(question.getTitle(), question.getContent()));
        return new SummaryResponse(result.summary(), "AI");
    }

    // 요약을 받지 못했을 때 대신할 답(폴백)입니다. 본문의 앞 40자를 보여 줍니다.
    // summarize 와 같은 인자를 받고, 맨 뒤에 실패한 이유를 하나 더 받습니다.
    private SummaryResponse usePreview(QuestionResponse question, Throwable reason) {
        log.warn("[SummaryService] 본문 앞부분으로 대신합니다. 이유: {}", reason.getClass().getSimpleName());
        String content = question.getContent();
        String preview = content.length() <= PREVIEW_LENGTH
                ? content : content.substring(0, PREVIEW_LENGTH) + "…";
        return new SummaryResponse(preview, "본문 앞부분");
    }
}
