package com.example.qna.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import lombok.extern.slf4j.Slf4j;

// 모든 요청의 메서드·경로·상태 코드·처리 시간을 남기는 필터입니다.
// FilterConfig에서 FilterRegistrationBean으로 등록합니다.
@Slf4j
public class RequestLogFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        long start = System.currentTimeMillis();
        log.info("[RequestLogFilter] 요청 {} {}", httpRequest.getMethod(), httpRequest.getRequestURI());

        // 다음 차단기로 넘깁니다. 이 줄을 빠뜨리면 응답이 비어 있습니다.
        chain.doFilter(request, response);

        long elapsed = System.currentTimeMillis() - start;
        log.info("[RequestLogFilter] 응답 {} {} 상태 {} ({}ms)",
                httpRequest.getMethod(), httpRequest.getRequestURI(), httpResponse.getStatus(), elapsed);
    }
}
