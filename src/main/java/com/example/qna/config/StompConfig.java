package com.example.qna.config;

import com.example.qna.chat.StompRoomGuard;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

// 웹소켓 위에서 STOMP 로 이야기하게 합니다.
@Configuration
@EnableWebSocketMessageBroker
public class StompConfig implements WebSocketMessageBrokerConfigurer {

    private final StompRoomGuard roomGuard;
    private final TaskScheduler scheduler;

    public StompConfig(StompRoomGuard roomGuard, @Lazy TaskScheduler messageBrokerTaskScheduler) {
        this.roomGuard = roomGuard;
        this.scheduler = messageBrokerTaskScheduler;
    }

    // 브라우저가 웹소켓으로 붙는 주소입니다.
    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws");
    }

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        // /app 으로 시작하는 주소로 보낸 말은 우리 컨트롤러(@MessageMapping)가 받습니다.
        registry.setApplicationDestinationPrefixes("/app");
        // /topic 으로 시작하는 주소는 방송 채널입니다. 구독한 사람 모두에게 나눠 줍니다.
        // 10초 동안 조용하면 서로 빈 줄을 보내 살아 있는지 확인합니다.
        registry.enableSimpleBroker("/topic")
                .setHeartbeatValue(new long[] {10_000, 10_000})
                .setTaskScheduler(scheduler);
    }

    // 손님이 보낸 모든 STOMP 메시지는 컨트롤러와 중개소에 닿기 전에 이 검사대를 지납니다.
    @Override
    public void configureClientInboundChannel(ChannelRegistration registration) {
        registration.interceptors(roomGuard);
    }
}
