package com.example.qna.config;

import com.example.qna.jwt.JwtAuthenticationFilter;
import com.example.qna.jwt.JwtProvider;
import com.example.qna.security.JsonAccessDeniedHandler;
import com.example.qna.security.JsonAuthenticationEntryPoint;
import com.example.qna.security.JsonSessionExpiredStrategy;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.session.SessionRegistryImpl;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.authentication.session.ChangeSessionIdAuthenticationStrategy;
import org.springframework.security.web.authentication.session.CompositeSessionAuthenticationStrategy;
import org.springframework.security.web.authentication.session.ConcurrentSessionControlAuthenticationStrategy;
import org.springframework.security.web.authentication.session.RegisterSessionAuthenticationStrategy;
import org.springframework.security.web.authentication.session.SessionAuthenticationStrategy;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.session.HttpSessionEventPublisher;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

// 시큐리티를 어떻게 쓸지 정하는 자리입니다.
@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final JsonAuthenticationEntryPoint authenticationEntryPoint;
    private final JsonAccessDeniedHandler accessDeniedHandler;
    private final JsonSessionExpiredStrategy sessionExpiredStrategy;
    private final JwtProvider jwtProvider;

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
                // 한 계정이 동시에 가질 수 있는 세션 수를 제한합니다.
                // 이 설정이 밀려난 세션을 가로채는 ConcurrentSessionFilter 를 체인에 넣고,
                // 아래 sessionRegistry 를 그 필터와 우리 로그인 코드가 함께 보게 합니다.
                .sessionManagement(session -> session
                        .maximumSessions(1)
                        // 정원을 넘으면 새 로그인을 막을지(true), 앞 자리를 밀어낼지(false) 정합니다.
                        // 다만 이 값은 시큐리티가 직접 처리하는 로그인에만 쓰입니다. 우리 로그인은 아래 전략 빈의 값을 따릅니다.
                        .maxSessionsPreventsLogin(false)
                        // 밀려난 세션이 다음 요청을 보냈을 때 돌려줄 응답입니다. 안 주면 평문 안내가 나갑니다.
                        .expiredSessionStrategy(sessionExpiredStrategy)
                        .sessionRegistry(sessionRegistry()))
                // 막혔을 때 무엇을 돌려줄지 정합니다. 안 주면 둘 다 403이 됩니다.
                .exceptionHandling(handling -> handling
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler))
                // 출입증을 확인하는 필터를 체인에 끼웁니다.
                // 아이디·비밀번호로 로그인을 처리하는 필터(UsernamePasswordAuthenticationFilter)의 자리 바로 앞입니다.
                .addFilterBefore(new JwtAuthenticationFilter(jwtProvider), UsernamePasswordAuthenticationFilter.class);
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

    // 로그인에 성공했을 때 세션에 대해 할 일 셋을 순서대로 묶습니다.
    //   1. 동시 접속 수를 검사하고(초과하면 오래된 세션을 밀어낼 표시),
    //   2. 세션 번호표를 새로 발급하고(세션 고정 방어),
    //   3. 이 세션을 "이 사람의 세션"으로 명단에 올립니다.
    // 순서가 중요합니다. 번호표를 바꾸기 전에 검사하고, 바꾼 뒤의 번호로 명단에 올려야 합니다.
    @Bean
    public SessionAuthenticationStrategy sessionAuthenticationStrategy() {
        ConcurrentSessionControlAuthenticationStrategy concurrentControl =
                new ConcurrentSessionControlAuthenticationStrategy(sessionRegistry());
        concurrentControl.setMaximumSessions(1);
        concurrentControl.setExceptionIfMaximumExceeded(false);

        return new CompositeSessionAuthenticationStrategy(List.of(
                concurrentControl,
                new ChangeSessionIdAuthenticationStrategy(),
                new RegisterSessionAuthenticationStrategy(sessionRegistry())));
    }

    // 누구의 세션이 몇 개 살아 있는지 적어 두는 명단입니다. 위 전략과 필터가 같은 명단을 봅니다.
    @Bean
    public SessionRegistry sessionRegistry() {
        return new SessionRegistryImpl();
    }

    // 세션이 사라지면 그 사실을 명단에 알려 줍니다. 없으면 밀려난 자리가 명단에 계속 남습니다.
    @Bean
    public HttpSessionEventPublisher httpSessionEventPublisher() {
        return new HttpSessionEventPublisher();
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
