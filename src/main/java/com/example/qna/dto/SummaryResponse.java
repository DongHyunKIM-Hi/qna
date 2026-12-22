package com.example.qna.dto;

// 우리 API 가 손님에게 돌려주는 요약입니다. 누가 만든 요약인지(source)도 함께 알려 줍니다.
public record SummaryResponse(String summary, String source) {
}
