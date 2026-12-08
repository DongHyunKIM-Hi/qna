package com.example.qna.config;

import com.example.qna.security.JsonAccessDeniedHandler;
import com.example.qna.security.JsonAuthenticationEntryPoint;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.session.ChangeSessionIdAuthenticationStrategy;
import org.springframework.security.web.authentication.session.SessionAuthenticationStrategy;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

// 시큐리티를 어떻게 쓸지 정하는 자리입니다.
@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final JsonAuthenticationEntryPoint authenticationEntryPoint;
    private final JsonAccessDeniedHandler accessDeniedHandler;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // 다른 출처(프론트엔드)에서 부르는 것을 허용합니다. 규칙은 아래 빈에 적습니다.
                // 이 줄이 있어야 preflight(OPTIONS)가 인증 검사 전에 통과합니다.
                .cors(Customizer.withDefaults())
                // CSRF 보호를 켜 두되, 토큰을 쿠키로 내려 줘서 JSON 클라이언트가 읽을 수 있게 합니다.
                // spa() 는 저장소(쿠키)와 처리기를 짝이 맞게 한 번에 바꿔 줍니다.
                .csrf(csrf -> csrf
                        .spa()
                        // 로그인·가입은 토큰 검사에서 뺍니다. 처음 들어온 화면에는 아직 토큰 쿠키가 없을 수 있습니다.
                        .ignoringRequestMatchers("/api/auth/login", "/api/auth/signup"))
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

    // 로그인에 성공하면 세션 번호표를 새로 발급합니다.
    // 로그인 전에 들고 있던 번호표(공격자가 미리 심어 둔 것일 수 있습니다)를 그대로 쓰지 않게 합니다.
    @Bean
    public SessionAuthenticationStrategy sessionAuthenticationStrategy() {
        return new ChangeSessionIdAuthenticationStrategy();
    }

    // 어느 출처에서, 어떤 방법으로, 쿠키를 싣고 부르는 것을 허용할지 적습니다.
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        // 허용할 출처를 하나하나 적습니다. 아래 setAllowCredentials(true) 때문에 "*" 는 쓸 수 없습니다.
        config.setAllowedOrigins(List.of("http://localhost:5173"));
        config.setAllowedMethods(List.of("GET", "POST", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Content-Type", "X-XSRF-TOKEN"));
        // 쿠키(세션·XSRF-TOKEN)를 주고받아야 하므로 켭니다.
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
