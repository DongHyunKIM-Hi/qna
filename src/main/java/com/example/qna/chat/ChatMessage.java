package com.example.qna.chat;

// 방에 있는 사람 모두가 받는 말입니다.
public record ChatMessage(Long questionId, String sender, String text) {
}
