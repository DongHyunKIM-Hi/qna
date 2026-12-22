package com.example.qna.service;

import com.example.qna.dto.QuestionResponse;
import com.example.qna.dto.SummaryResponse;
import com.example.qna.summary.SummaryApi;
import com.example.qna.summary.SummaryRequest;
import com.example.qna.summary.SummaryResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SummaryService {

    private final SummaryApi summaryApi;

    // 메서드를 부르는 것처럼 보이지만, 실제로는 바깥 요약 서버에 HTTP 요청을 보냅니다.
    public SummaryResponse summarize(QuestionResponse question) {
        SummaryResult result = summaryApi.summarize(
                new SummaryRequest(question.getTitle(), question.getContent()));
        return new SummaryResponse(result.summary(), "AI");
    }
}
