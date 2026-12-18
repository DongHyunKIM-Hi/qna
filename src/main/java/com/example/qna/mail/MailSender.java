package com.example.qna.mail;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

// 메일을 보내는 척만 합니다. 진짜 메일 서버에 연결하지 않으므로 수업 중에 메일이 나가지 않습니다.
// 대신 메일 서버가 느려서 한 통에 1초가 걸린다고 칩니다.
@Slf4j
@Component
public class MailSender {

    public void send(String to, String title) {
        log.info("[MailSender] 메일 보내기 시작 to={} title={}", to, title);
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
        log.info("[MailSender] 메일 보내기 끝 to={}", to);
    }
}
