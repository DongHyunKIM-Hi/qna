package com.example.qna.summary;

// 요약 서버에 보내는 본문입니다.
public record SummaryRequest(String title, String content) {
}
