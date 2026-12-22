package com.example.qna.config;

import com.example.qna.resolver.LoginMemberIdArgumentResolver;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.AsyncSupportConfigurer;
import org.springframework.web.servlet.config.annotation.ContentNegotiationConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

// 컨트롤러가 @LoginMemberId 로 회원 번호를 받을 수 있게 리졸버를 등록합니다.
@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {

    private final LoginMemberIdArgumentResolver loginMemberIdArgumentResolver;
    private final ThreadPoolTaskExecutor streamExecutor;


    // 이 줄을 빠뜨리면 @LoginMemberId에 아무 경고 없이 null이 들어옵니다.
    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
        resolvers.add(loginMemberIdArgumentResolver);
    }

    // 손님이 이벤트 스트림만 받겠다고 적어 보냈어도(Accept: text/event-stream), 실패는 JSON 으로 알려 줍니다.
    // 그래서 Accept 헤더를 보지 않고, 무엇이든 받는 손님으로 칩니다.
    @Override
    public void configureContentNegotiation(ContentNegotiationConfigurer configurer) {
        configurer.ignoreAcceptHeader(true).defaultContentType(MediaType.ALL);
    }

    // 조각을 흘려보내는 일을 맡을 실행기를 정합니다. 정하지 않으면 스프링이 조각을 보낼 때마다 스레드를 새로 만듭니다.
    @Override
    public void configureAsyncSupport(AsyncSupportConfigurer configurer) {
        configurer.setTaskExecutor(streamExecutor);
    }
}
