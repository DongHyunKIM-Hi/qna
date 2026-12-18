package com.example.qna.mail;

import com.example.qna.event.MemberSignedUpEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

// 가입 이벤트를 듣고 환영 메일을 보냅니다.
@Slf4j
@Component
@RequiredArgsConstructor
public class WelcomeMailListener {

    private final MailSender mailSender;

    // 가입 트랜잭션이 커밋된 뒤에 부릅니다. 가입이 롤백되면 부르지 않으므로 메일도 나가지 않습니다.
    @TransactionalEventListener
    public void sendWelcomeMail(MemberSignedUpEvent event) {
        log.info("[WelcomeMailListener] 가입 이벤트를 받았습니다 memberId={}", event.memberId());
        mailSender.send(event.email(), event.nickname() + "님, 가입을 환영합니다");
    }
}
