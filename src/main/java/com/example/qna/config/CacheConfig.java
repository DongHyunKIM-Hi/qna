package com.example.qna.config;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Configuration;

// 캐시 애너테이션을 켜는 스위치입니다. 이 애너테이션이 없으면 @Cacheable 을 붙여도 아무 일도 일어나지 않습니다.
@Configuration
@EnableCaching
public class CacheConfig {
}
