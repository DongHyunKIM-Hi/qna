package com.example.qna.security;

import tools.jackson.databind.ObjectMapper;
import com.example.qna.dto.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.csrf.CsrfException;
import org.springframework.stereotype.Component;

// 로그인은 했는데 권한이 없을 때, 그리고 CSRF 토큰 검사에 막혔을 때 무엇을 돌려줄지 정합니다.
@Component
@RequiredArgsConstructor
public class JsonAccessDeniedHandler implements AccessDeniedHandler {

    private final ObjectMapper objectMapper;

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
            AccessDeniedException accessDeniedException) throws IOException {
        response.setStatus(HttpStatus.FORBIDDEN.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        // CsrfFilter 가 막았으면, 권한 거절과 구별되게 따로 알립니다.
        if (accessDeniedException instanceof CsrfException) {
            objectMapper.writeValue(response.getWriter(),
                    ApiResponse.error("INVALID_CSRF_TOKEN", "CSRF 토큰이 없거나 맞지 않습니다"));
            return;
        }
        objectMapper.writeValue(response.getWriter(),
                ApiResponse.error("FORBIDDEN", "권한이 없습니다"));
    }
}
