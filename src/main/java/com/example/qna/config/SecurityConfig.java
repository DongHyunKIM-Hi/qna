package com.example.qna.config;

import com.example.qna.jwt.JwtAuthenticationFilter;
import com.example.qna.jwt.JwtProvider;
import com.example.qna.security.JsonAccessDeniedHandler;
import com.example.qna.security.JsonAuthenticationEntryPoint;
import jakarta.servlet.DispatcherType;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

// 시큐리티를 어떻게 쓸지 정하는 자리입니다.
@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final JsonAuthenticationEntryPoint authenticationEntryPoint;
    private final JsonAccessDeniedHandler accessDeniedHandler;
    private final JwtProvider jwtProvider;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // 다른 출처(프론트엔드)에서 부르는 것을 허용합니다. 규칙은 아래 빈에 적습니다.
                // 이 줄이 있어야 preflight(OPTIONS)가 인증 검사 전에 통과합니다.
                .cors(Customizer.withDefaults())
                // 신원은 이제 쿠키가 아니라 Authorization 헤더의 출입증으로 옵니다.
                // 브라우저는 이 헤더를 알아서 붙이지 않으므로, 다른 사이트가 시킨 요청에는 출입증이 실리지 않습니다.
                // 그래서 CSRF 토큰 검사를 끕니다.
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        // 흘려보내던 답이 끝나면 톰캣이 같은 요청을 한 번 더 체인에 태웁니다(ASYNC). 신원은 처음에 확인했으므로 통과시킵니다.
                        .dispatcherTypeMatchers(DispatcherType.ASYNC).permitAll()
                        // 로그인·가입은 아직 신원이 없는 상태에서 부르는 요청입니다.
                        .requestMatchers("/api/auth/**").permitAll()
                        // 조회는 로그인하지 않아도 됩니다.
                        .requestMatchers(HttpMethod.GET, "/api/questions", "/api/questions/**").permitAll()
                        // 웹소켓으로 붙는 요청에는 출입증을 실을 수 없습니다. 붙은 뒤에 StompRoomGuard 가 확인합니다.
                        .requestMatchers("/ws").permitAll()
                        // GraphQL 은 주소가 하나뿐이라 조회와 변경을 주소로 나눌 수 없습니다. 권한은 서비스와 QuestionGraphController 가 확인합니다.
                        .requestMatchers("/graphql", "/graphiql").permitAll()
                        // 실험용 경로는 열어 둡니다.
                        .requestMatchers("/lab/**").permitAll()
                        // 관리자 API는 역할까지 봅니다. 인터셉터가 하던 일입니다.
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        // 살아 있는지 묻는 주소는 로그인 없이도 답합니다. 묻는 쪽이 사람이 아니라 장비이기 때문입니다.
                        .requestMatchers("/actuator/health").permitAll()
                        // 앱의 속사정을 보여 주는 나머지 액추에이터는 관리자만 봅니다.
                        .requestMatchers("/actuator/**").hasRole("ADMIN")
                        // 나머지는 로그인해야 합니다.
                        .anyRequest().authenticated())
                // 시큐리티는 세션을 만들지도, 세션에서 신원을 찾지도 않습니다.
                // 신원은 요청마다 출입증으로 확인합니다.
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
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

    // 어느 출처에서, 어떤 방법으로, 쿠키를 싣고 부르는 것을 허용할지 적습니다.
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        // 허용할 출처를 하나하나 적습니다. 아래 setAllowCredentials(true) 때문에 "*" 는 쓸 수 없습니다.
        config.setAllowedOrigins(List.of("http://localhost:5173"));
        config.setAllowedMethods(List.of("GET", "POST", "PATCH", "DELETE", "OPTIONS"));
        // 프론트엔드가 출입증을 실어 보낼 수 있게 Authorization 헤더를 허용합니다.
        config.setAllowedHeaders(List.of("Content-Type", "Authorization"));
        // 최근 본 질문은 여전히 세션 쿠키로 오가므로 켜 둡니다.
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
