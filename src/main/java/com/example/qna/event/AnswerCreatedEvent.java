package com.example.qna.event;

import com.example.qna.dto.AnswerResponse;

// "질문에 답변이 달렸다"는 사실을 담는 이벤트입니다.
public record AnswerCreatedEvent(Long questionId, AnswerResponse answer) {
}
