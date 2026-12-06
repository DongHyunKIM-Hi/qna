package com.example.qna.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.filter.OncePerRequestFilter;

// 쓰기 요청(POST·PATCH·DELETE)에 X-Member-Id 헤더가 있는지만 보는 필터입니다.
// 헤더가 "적혀 있는지"만 볼 수 있고, 적힌 번호가 진짜 그 사람인지는 알 수 없습니다.
@Slf4j
public class IdentityHeaderFilter extends OncePerRequestFilter {

    private static final Set<String> WRITE_METHODS = Set.of("POST", "PATCH", "DELETE");

    // 로그인과 가입은 아직 신원이 없는 상태에서 부르는 요청입니다.
    // 여기까지 막으면 아무도 로그인할 수 없습니다.
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return request.getRequestURI().startsWith("/api/auth/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        log.info("[IdentityHeaderFilter] 검사 {} {}", request.getMethod(), request.getRequestURI());

        if (WRITE_METHODS.contains(request.getMethod()) && request.getHeader("X-Member-Id") == null) {
            log.info("[IdentityHeaderFilter] X-Member-Id 헤더가 없어 401로 돌려보냅니다");
            writeUnauthorized(response);
            return; // chain.doFilter를 부르지 않으면 여기서 되돌려 보내는 것입니다.
        }

        chain.doFilter(request, response);
    }

    // 필터는 스프링 MVC 바깥이라 공통 응답 JSON을 손으로 적어야 합니다.
    private void writeUnauthorized(HttpServletResponse response) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write("""
                {"success":false,"data":null,"error":{"code":"UNAUTHENTICATED","message":"X-Member-Id 헤더가 없습니다"}}""");
    }
}
