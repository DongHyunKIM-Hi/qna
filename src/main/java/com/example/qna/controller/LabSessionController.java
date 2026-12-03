package com.example.qna.controller;

import com.example.qna.dto.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// 세션 번호표와 보관함 상태를 들여다보는 실험용 API입니다.
@RestController
@RequestMapping("/lab/session")
public class LabSessionController {

    // 조회만 하므로 getSession(false)를 씁니다. true로 부르면 없을 때 새로 만들어 버립니다.
    @GetMapping("/info")
    public ApiResponse<Map<String, Object>> info(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        Map<String, Object> info = new LinkedHashMap<>();
        if (session == null) {
            info.put("exists", false);
            info.put("message", "이 요청에는 세션이 없습니다");
            return ApiResponse.ok(info);
        }
        info.put("exists", true);
        info.put("sessionId", session.getId());
        info.put("createdAt", toLocalDateTime(session.getCreationTime()));
        info.put("lastAccessedAt", toLocalDateTime(session.getLastAccessedTime()));
        info.put("timeoutSeconds", session.getMaxInactiveInterval());
        return ApiResponse.ok(info);
    }

    // 보관함 칸을 비웁니다. 다음 요청부터는 새 번호표를 받습니다.
    @PostMapping("/invalidate")
    public ApiResponse<String> invalidate(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return ApiResponse.ok("무효화할 세션이 없습니다");
        }
        session.invalidate();
        return ApiResponse.ok("세션을 무효화했습니다");
    }

    private LocalDateTime toLocalDateTime(long epochMillis) {
        return LocalDateTime.ofInstant(Instant.ofEpochMilli(epochMillis), ZoneId.systemDefault());
    }
}
