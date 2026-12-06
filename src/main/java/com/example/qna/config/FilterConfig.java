package com.example.qna.config;

import com.example.qna.filter.RequestLogFilter;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// 요청 로그만 남깁니다. 신원 검사는 시큐리티가 합니다.
@Configuration
public class FilterConfig {

    @Bean
    public FilterRegistrationBean<RequestLogFilter> requestLogFilter() {
        FilterRegistrationBean<RequestLogFilter> registration =
                new FilterRegistrationBean<>(new RequestLogFilter());
        registration.setOrder(1); // 숫자가 작을수록 정문에 가깝습니다.
        registration.addUrlPatterns("/*");
        return registration;
    }

}
