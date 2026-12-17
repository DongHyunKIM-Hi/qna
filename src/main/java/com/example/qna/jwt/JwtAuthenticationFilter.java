package com.example.qna.jwt;

import com.example.qna.security.MemberUserDetails;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

// 요청의 Authorization 헤더에서 출입증을 꺼내 도장을 확인하고, 이번 요청의 신원으로 올려 둡니다.
// 출입증이 없거나 틀려도 여기서 막지 않습니다. 막는 일은 뒤에 있는 인가 단계가 합니다.
@Slf4j
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtProvider jwtProvider;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith(BEARER_PREFIX)) {
            String token = header.substring(BEARER_PREFIX.length());
            try {
                Claims claims = jwtProvider.parse(token);
                Long memberId = Long.valueOf(claims.getSubject());
                String role = claims.get("role", String.class);

                // DB를 읽지 않고, 출입증에 적힌 값만으로 "로그인한 사람"을 만듭니다.
                MemberUserDetails principal = new MemberUserDetails(memberId, role);
                Authentication authentication = new UsernamePasswordAuthenticationToken(
                        principal, null, principal.getAuthorities());

                // 확인한 결과를 이번 요청에만 담습니다. 세션에는 저장하지 않습니다.
                SecurityContext context = SecurityContextHolder.createEmptyContext();
                context.setAuthentication(authentication);
                SecurityContextHolder.setContext(context);
                log.info("[JwtAuthenticationFilter] 출입증 확인 memberId={} role={}", memberId, role);
            } catch (JwtException | IllegalArgumentException e) {
                // 도장이 맞지 않거나, 만료되었거나, 모양이 틀린 출입증입니다. 신원 없이 그대로 넘깁니다.
                log.info("[JwtAuthenticationFilter] 출입증 거절 {}", e.getClass().getSimpleName());
            }
        }
        filterChain.doFilter(request, response);
    }
}
