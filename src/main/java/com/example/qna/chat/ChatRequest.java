package com.example.qna.chat;

// 손님이 보낸 말입니다. 누가 보냈는지는 적지 않습니다. 서버가 연결의 신원에서 꺼냅니다.
public record ChatRequest(String text) {
}
