package com.example.qna.config;

import com.example.qna.filter.IdentityHeaderFilter;
import com.example.qna.filter.RequestLogFilter;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// 필터는 @Component 없이 FilterRegistrationBean으로만 등록합니다.
// 두 방법을 같이 쓰면 같은 필터가 두 번 돕니다.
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

    @Bean
    public FilterRegistrationBean<IdentityHeaderFilter> identityHeaderFilter() {
        FilterRegistrationBean<IdentityHeaderFilter> registration =
                new FilterRegistrationBean<>(new IdentityHeaderFilter());
        registration.setOrder(2);
        registration.addUrlPatterns("/api/*"); // /lab 실험 경로는 검사하지 않습니다.
        return registration;
    }
}
