package com.example.qna.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

// @Scheduled 를 켜는 스위치입니다. 이 애너테이션이 없으면 @Scheduled 를 붙여도 아무 일도 일어나지 않습니다.
@Configuration
@EnableScheduling
public class SchedulingConfig {
}
