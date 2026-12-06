package com.example.qna.filter;

import com.example.qna.config.SessionConst;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.filter.OncePerRequestFilter;

// 쓰기 요청에 "로그인한 사람"이 있는지 봅니다.
// 헤더가 아니라 서버 보관함을 봅니다. 요청하는 쪽이 고칠 수 없습니다.
@Slf4j
public class SessionAuthFilter extends OncePerRequestFilter {

    private static final Set<String> WRITE_METHODS = Set.of("POST", "PATCH", "DELETE");

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return request.getRequestURI().startsWith("/api/auth/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        log.info("[SessionAuthFilter] 검사 {} {}", request.getMethod(), request.getRequestURI());

        if (WRITE_METHODS.contains(request.getMethod()) && loginMemberId(request) == null) {
            log.info("[SessionAuthFilter] 로그인한 사람이 없어 401로 돌려보냅니다");
            writeUnauthorized(response);
            return;
        }

        chain.doFilter(request, response);
    }

    // 세션이 없으면 만들지 않습니다. 읽기만 합니다.
    private Long loginMemberId(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session == null ? null : (Long) session.getAttribute(SessionConst.LOGIN_MEMBER_ID);
    }

    private void writeUnauthorized(HttpServletResponse response) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write("""
                {"success":false,"data":null,"error":{"code":"UNAUTHENTICATED","message":"로그인이 필요합니다"}}""");
    }
}
