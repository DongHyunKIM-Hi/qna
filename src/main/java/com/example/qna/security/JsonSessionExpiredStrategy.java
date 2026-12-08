package com.example.qna.security;

import tools.jackson.databind.ObjectMapper;
import com.example.qna.dto.ApiResponse;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.web.session.SessionInformationExpiredEvent;
import org.springframework.security.web.session.SessionInformationExpiredStrategy;
import org.springframework.stereotype.Component;

// 다른 곳에서 같은 계정으로 로그인해 이 세션이 밀려났을 때 무엇을 돌려줄지 정합니다.
// 이것을 주지 않으면 시큐리티는 평문 안내 문구를 돌려줍니다. 우리는 다른 응답과 같은 JSON 모양으로 맞춥니다.
@Component
@RequiredArgsConstructor
public class JsonSessionExpiredStrategy implements SessionInformationExpiredStrategy {

    private final ObjectMapper objectMapper;

    @Override
    public void onExpiredSessionDetected(SessionInformationExpiredEvent event) throws IOException {
        HttpServletResponse response = event.getResponse();
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        objectMapper.writeValue(response.getWriter(),
                ApiResponse.error("SESSION_EXPIRED", "다른 곳에서 로그인하여 이 세션이 만료되었습니다"));
    }
}
