package com.example.qna.exception;

// 검사 서버가 글 내용을 통과시키지 않았다는 예외입니다.
public class BadContentException extends RuntimeException {

    public BadContentException(String message) {
        super(message);
    }
}
