package com.example.qna.mail;

import com.example.qna.event.MemberSignedUpEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

// 가입 이벤트를 듣고 환영 메일을 보냅니다.
@Slf4j
@Component
@RequiredArgsConstructor
public class WelcomeMailListener {

    private final MailSender mailSender;

    // MemberSignedUpEvent 가 발행되면 스프링이 이 메서드를 부릅니다. 매개변수의 타입으로 어떤 이벤트를 들을지 정합니다.
    @EventListener
    public void sendWelcomeMail(MemberSignedUpEvent event) {
        log.info("[WelcomeMailListener] 가입 이벤트를 받았습니다 memberId={}", event.memberId());
        mailSender.send(event.email(), event.nickname() + "님, 가입을 환영합니다");
    }
}
