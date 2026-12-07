package com.example.qna.config;

import com.example.qna.security.JsonAccessDeniedHandler;
import com.example.qna.security.JsonAuthenticationEntryPoint;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;

// 시큐리티를 어떻게 쓸지 정하는 자리입니다.
@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final JsonAuthenticationEntryPoint authenticationEntryPoint;
    private final JsonAccessDeniedHandler accessDeniedHandler;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // csrf.disable() 을 지웠습니다. 이제 CSRF 보호가 켜집니다.
                // 상태를 바꾸는 요청(POST·PATCH·DELETE)에는 토큰이 있어야 합니다.
                .authorizeHttpRequests(auth -> auth
                        // 로그인·가입은 아직 신원이 없는 상태에서 부르는 요청입니다.
                        .requestMatchers("/api/auth/**").permitAll()
                        // 조회는 로그인하지 않아도 됩니다.
                        .requestMatchers(HttpMethod.GET, "/api/questions", "/api/questions/**").permitAll()
                        // 실험용 경로는 열어 둡니다.
                        .requestMatchers("/lab/**").permitAll()
                        // 관리자 API는 역할까지 봅니다. 인터셉터가 하던 일입니다.
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        // 나머지는 로그인해야 합니다.
                        .anyRequest().authenticated())
                // 막혔을 때 무엇을 돌려줄지 정합니다. 안 주면 둘 다 403이 됩니다.
                .exceptionHandling(handling -> handling
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler));
        return http.build();
    }

    // 비밀번호를 어떤 방식으로 저장할지 정합니다.
    // 저장값 앞에 {bcrypt} 같은 표시가 붙어서, 나중에 방식을 바꿔도 옛 값을 읽을 수 있습니다.
    @Bean
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    // 로그인할 때 "이 이메일과 비밀번호가 맞는가"를 물어볼 상대입니다.
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    // 확인한 결과를 세션에 넣고 꺼내는 쪽입니다.
    @Bean
    public SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }
}
