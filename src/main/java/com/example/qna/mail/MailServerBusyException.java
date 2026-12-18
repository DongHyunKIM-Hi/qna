package com.example.qna.mail;

// 메일 서버가 잠깐 바빠서 메일을 받지 못했다는 예외입니다. 조금 기다렸다가 다시 보내면 받을 수 있습니다.
public class MailServerBusyException extends RuntimeException {

    public MailServerBusyException(String message) {
        super(message);
    }
}
