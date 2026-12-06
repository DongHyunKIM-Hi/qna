package com.example.qna.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

// 시큐리티를 어떻게 쓸지 정하는 자리입니다.
// 아직은 "아무것도 막지 말라"고만 적습니다. 막는 일은 우리 필터가 하고 있습니다.
@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // 브라우저 폼이 아니라 JSON API라 지금은 끕니다. 이 선택은 뒤에서 다시 봅니다.
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth.anyRequest().permitAll());
        return http.build();
    }
}
