package com.example.qna.chat;

import com.example.qna.exception.ForbiddenException;
import com.example.qna.jwt.JwtProvider;
import com.example.qna.service.QuestionService;
import java.security.Principal;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.stereotype.Component;

// 손님이 보낸 STOMP 메시지를 검사하는 검사대입니다. 여기서 예외가 나면 스프링이 ERROR 를 보내고 연결을 끊습니다.
@Component
@RequiredArgsConstructor
public class StompRoomGuard implements ChannelInterceptor {

    // 들어도 되는 주소와 말해도 되는 주소는 이 두 모양뿐입니다.
    private static final Pattern LISTEN = Pattern.compile("/topic/questions/(\\d+)/chat");
    private static final Pattern SPEAK = Pattern.compile("/app/questions/(\\d+)/chat");

    private final JwtProvider jwtProvider;
    private final QuestionService questionService;

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        // 살아 있는지 확인하는 빈 줄에는 명령이 없습니다.
        if (accessor == null || accessor.getCommand() == null) {
            return message;
        }
        switch (accessor.getCommand()) {
            case CONNECT -> accessor.setUser(authenticate(accessor));
            case SUBSCRIBE -> checkRoom(LISTEN, accessor);
            case SEND -> checkRoom(SPEAK, accessor);
            default -> { }
        }
        return message;
    }

    // 처음 붙을 때 한 번 출입증을 확인합니다. 그 뒤로 이 연결에서 오는 말은 모두 이 사람의 것입니다.
    private Principal authenticate(StompHeaderAccessor accessor) {
        String header = accessor.getFirstNativeHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            throw new ForbiddenException("로그인이 필요합니다");
        }
        // Principal 은 이름 하나만 알려 주면 되는 "이 연결의 주인"입니다. 이름 자리에 회원 번호를 적습니다.
        String memberId = jwtProvider.parse(header.substring("Bearer ".length())).getSubject();
        return () -> memberId;
    }

    // 정한 모양의 주소인지, 그 질문을 볼 수 있는 사람인지 확인합니다.
    private void checkRoom(Pattern allowed, StompHeaderAccessor accessor) {
        Principal user = accessor.getUser();
        Matcher matcher = allowed.matcher(String.valueOf(accessor.getDestination()));
        if (user == null || !matcher.matches()) {
            throw new ForbiddenException("쓸 수 없는 주소입니다");
        }
        questionService.getQuestion(Long.valueOf(matcher.group(1)), Long.valueOf(user.getName()));
    }
}
