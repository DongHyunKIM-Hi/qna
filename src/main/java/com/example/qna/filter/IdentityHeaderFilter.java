package com.example.qna.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;

// 쓰기 요청(POST·PATCH·DELETE)에 X-Member-Id 헤더가 있는지만 보는 필터입니다.
// 헤더가 "적혀 있는지"만 볼 수 있고, 적힌 번호가 진짜 그 사람인지는 알 수 없습니다.
@Slf4j
public class IdentityHeaderFilter implements Filter {

    private static final Set<String> WRITE_METHODS = Set.of("POST", "PATCH", "DELETE");

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        log.info("[IdentityHeaderFilter] 검사 {} {}", httpRequest.getMethod(), httpRequest.getRequestURI());

        if (WRITE_METHODS.contains(httpRequest.getMethod()) && httpRequest.getHeader("X-Member-Id") == null) {
            log.info("[IdentityHeaderFilter] X-Member-Id 헤더가 없어 401로 돌려보냅니다");
            writeUnauthorized(httpResponse);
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
