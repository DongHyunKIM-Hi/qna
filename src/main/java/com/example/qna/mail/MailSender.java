package com.example.qna.mail;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import lombok.extern.slf4j.Slf4j;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

// 메일을 보내는 척만 합니다. 진짜 메일 서버에 연결하지 않으므로 수업 중에 메일이 나가지 않습니다.
// 대신 메일 서버가 느려서 한 통에 1초가 걸린다고 칩니다.
@Slf4j
@Component
public class MailSender {

    // 실습용: 주소마다 몇 번째로 보내는지 셉니다. 여러 스레드가 함께 쓰므로 ConcurrentHashMap 입니다.
    private final Map<String, Integer> attempts = new ConcurrentHashMap<>();

    // 부른 쪽은 이 메서드가 끝나기를 기다리지 않습니다. 메일은 mailExecutor 의 스레드가 보냅니다.
    // 메일 서버가 바쁘다는 예외가 나면 0.5초, 1초를 기다렸다가 최대 두 번 더 보냅니다.
    @Async("mailExecutor")
    @Retryable(includes = MailServerBusyException.class, maxRetries = 2, delay = 500, multiplier = 2)
    public void send(String to, String title) {
        int attempt = attempts.merge(to, 1, Integer::sum);
        log.info("[MailSender] 메일 보내기 시작 to={} title={} ({}번째 시도)", to, title, attempt);
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
        // 실습용 규칙 1: 받는 주소가 nobody 로 시작하면, 메일 서버가 없는 주소라며 거절했다고 칩니다.
        if (to.startsWith("nobody")) {
            throw new IllegalArgumentException("없는 주소입니다: " + to);
        }
        // 실습용 규칙 2: 받는 주소가 busy 로 시작하면, 처음 두 번은 메일 서버가 바빠서 받지 못했다고 칩니다.
        if (to.startsWith("busy") && attempt <= 2) {
            throw new MailServerBusyException("메일 서버가 바쁩니다");
        }
        log.info("[MailSender] 메일 보내기 끝 to={}", to);
    }
}
