package com.example.qna.ws;

import java.io.IOException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

// 받은 글자를 그대로 돌려주는 실습용 웹소켓입니다. 손님의 연결 하나가 WebSocketSession 하나입니다.
@Slf4j
@Component
public class EchoHandler extends TextWebSocketHandler {

    private final String serverName;

    public EchoHandler(@Value("${app.name:local}") String serverName) {
        this.serverName = serverName;
    }

    // 연결되자마자 서버가 먼저 말을 겁니다. 손님이 묻지 않아도 보낼 수 있습니다.
    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws IOException {
        log.info("[EchoHandler] 연결됐습니다");
        session.sendMessage(new TextMessage(serverName + " 에 연결됐습니다"));
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws IOException {
        log.info("[EchoHandler] 받은 말: {}", message.getPayload());
        session.sendMessage(new TextMessage("받았습니다: " + message.getPayload()));
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        log.info("[EchoHandler] 끊겼습니다. 이유 번호 {}", status.getCode());
    }
}
