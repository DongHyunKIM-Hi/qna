package com.example.qna.mail;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

// 메일을 보내는 척만 합니다. 진짜 메일 서버에 연결하지 않으므로 수업 중에 메일이 나가지 않습니다.
// 대신 메일 서버가 느려서 한 통에 1초가 걸린다고 칩니다.
@Slf4j
@Component
public class MailSender {

    // 부른 쪽은 이 메서드가 끝나기를 기다리지 않습니다. 메일은 mailExecutor 의 스레드가 보냅니다.
    @Async("mailExecutor")
    public void send(String to, String title) {
        log.info("[MailSender] 메일 보내기 시작 to={} title={}", to, title);
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
        // 실습용 규칙: 받는 주소가 nobody 로 시작하면, 메일 서버가 없는 주소라며 거절했다고 칩니다.
        if (to.startsWith("nobody")) {
            throw new IllegalArgumentException("없는 주소입니다: " + to);
        }
        log.info("[MailSender] 메일 보내기 끝 to={}", to);
    }
}
