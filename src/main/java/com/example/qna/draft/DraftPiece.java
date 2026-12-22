package com.example.qna.draft;

// 초안의 한 조각입니다. 글자만 보내면 받는 쪽이 맨 앞의 띄어쓰기 하나를 버립니다. 그래서 JSON 으로 감쌉니다.
public record DraftPiece(String text) {
}
