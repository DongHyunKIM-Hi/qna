package com.example.qna.dto;

// 검사 서버의 답입니다. 통과했는지(pass)와, 통과하지 못했다면 그 이유(reason)를 담습니다.
public record CheckResult(boolean pass, String reason) {
}
