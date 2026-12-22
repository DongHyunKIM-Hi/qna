package com.example.qna.config;

import java.util.Arrays;
import java.util.concurrent.ThreadPoolExecutor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.resilience.annotation.EnableResilientMethods;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

// @Async 를 켜는 스위치입니다. 이 애너테이션이 없으면 @Async 를 붙여도 아무 일도 일어나지 않습니다.
// AsyncConfigurer 를 구현하면 @Async 가 쓰는 도구를 바꿀 수 있습니다. 여기서는 예외 처리기를 바꿉니다.
// @EnableResilientMethods 는 @Retryable 을 켜는 스위치입니다. 이것도 없으면 @Retryable 이 아무 일도 하지 않습니다.
@Slf4j
@Configuration
@EnableAsync
@EnableResilientMethods
public class AsyncConfig implements AsyncConfigurer {

    // 메일만 맡는 실행기입니다. @Async("mailExecutor") 로 이 이름을 가리킵니다.
    @Bean
    public ThreadPoolTaskExecutor mailExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);     // 평소에는 스레드 2개가 메일을 보냅니다
        executor.setQueueCapacity(100);  // 둘 다 바쁘면 100통까지 줄을 세웁니다
        executor.setMaxPoolSize(4);      // 줄까지 가득 차면 스레드를 4개까지 늘립니다
        executor.setThreadNamePrefix("mail-");
        // 그래도 넘치면 거절하지 않고, 맡긴 스레드가 직접 보냅니다. 느려지지만 메일을 잃지 않습니다.
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        // 일을 맡길 때마다 요청 스레드의 요청 번호와 신원을 메일 스레드로 옮깁니다.
        executor.setTaskDecorator(new ContextCopyingTaskDecorator());
        return executor;
    }

    // 손님에게 흘려보내는 일만 맡는 실행기입니다. 조각 하나를 보낼 때마다 스레드를 잠깐 빌려 씁니다.
    @Bean
    public ThreadPoolTaskExecutor streamExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(8);
        executor.setThreadNamePrefix("stream-");
        return executor;
    }

    // 반환 타입이 void 인 @Async 메서드에서 예외가 나면 스프링이 이 처리기를 부릅니다.
    // 부른 쪽은 이미 다음 일로 넘어갔으므로, 여기서 남기지 않으면 실패를 아무도 모릅니다.
    @Override
    public AsyncUncaughtExceptionHandler getAsyncUncaughtExceptionHandler() {
        return (ex, method, params) -> log.error("[비동기 실패] {}{} 이유: {}",
                method.getName(), Arrays.toString(params), ex.getMessage());
    }
}
