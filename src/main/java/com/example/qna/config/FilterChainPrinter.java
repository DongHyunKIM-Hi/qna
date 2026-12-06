package com.example.qna.config;

import jakarta.servlet.Filter;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.ApplicationArguments;
import org.springframework.security.web.FilterChainProxy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.stereotype.Component;

// 스프링 시큐리티가 만들어 둔 필터 체인을 켤 때마다 찍어 줍니다.
// 설정을 바꿀 때마다 체인이 어떻게 달라지는지 눈으로 보기 위한 도구입니다.
@Slf4j
@Component
@RequiredArgsConstructor
public class FilterChainPrinter implements ApplicationRunner {

    private final FilterChainProxy filterChainProxy;

    @Override
    public void run(ApplicationArguments args) {
        for (SecurityFilterChain chain : filterChainProxy.getFilterChains()) {
            List<Filter> filters = chain.getFilters();
            log.info("[FilterChainPrinter] 시큐리티 필터 {}개", filters.size());
            int i = 1;
            for (Filter filter : filters) {
                log.info("[FilterChainPrinter] {}. {}", i++, filter.getClass().getSimpleName());
            }
        }
    }
}
