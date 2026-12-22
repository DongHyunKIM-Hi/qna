package com.example.qna.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.web.filter.OncePerRequestFilter;

// 모든 요청의 메서드·경로·상태 코드·처리 시간을 남기는 필터입니다.
// OncePerRequestFilter를 상속하면 한 요청에 한 번만 도는 것이 보장됩니다.
// 캐스팅이 없어지고 HttpServletRequest가 바로 들어옵니다.
@Slf4j
public class RequestLogFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        // 앞에 선 Nginx 가 요청 번호를 적어 보냈으면 그 번호를 씁니다. Nginx 의 기록과 앱의 로그를 같은 번호로 찾습니다.
        String requestId = request.getHeader("X-Request-Id");
        if (requestId == null) {
            requestId = UUID.randomUUID().toString().substring(0, 8);
        }
        // 번호를 MDC 에 넣습니다. 이 요청을 처리하는 동안 찍는 로그에 이 번호가 붙습니다.
        MDC.put("requestId", requestId);
        try {
            long start = System.currentTimeMillis();
            log.info("[RequestLogFilter] 요청 {} {}", request.getMethod(), request.getRequestURI());

            // 다음 차단기로 넘깁니다. 이 줄을 빠뜨리면 응답이 비어 있습니다.
            chain.doFilter(request, response);

            long elapsed = System.currentTimeMillis() - start;
            log.info("[RequestLogFilter] 응답 {} {} 상태 {} ({}ms)",
                    request.getMethod(), request.getRequestURI(), response.getStatus(), elapsed);
        } finally {
            // 이 스레드는 다음 요청에 다시 쓰이므로, 요청이 끝나면 번호를 지웁니다.
            MDC.remove("requestId");
        }
    }
}
