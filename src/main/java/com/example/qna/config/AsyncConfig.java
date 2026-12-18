package com.example.qna.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;

// @Async 를 켜는 스위치입니다. 이 애너테이션이 없으면 @Async 를 붙여도 아무 일도 일어나지 않습니다.
@Configuration
@EnableAsync
public class AsyncConfig {
}
