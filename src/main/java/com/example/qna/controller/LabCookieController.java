package com.example.qna.controller;

import com.example.qna.dto.ApiResponse;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// 쿠키 속성을 하나씩 실험하는 API입니다. 브라우저 DevTools의 Application 탭과 함께 봅니다.
@RestController
@RequestMapping("/lab/cookies")
public class LabCookieController {

    // 속성이 하나도 없는 쿠키입니다. 값을 브라우저에서 고칠 수 있다는 것을 실험합니다.
    @GetMapping("/simple")
    public ResponseEntity<ApiResponse<String>> simple() {
        ResponseCookie cookie = ResponseCookie.from("memberId", "2").build();
        return withCookie(cookie, "속성 없는 쿠키를 발급했습니다: memberId=2");
    }

    // HttpOnly: 자바스크립트(document.cookie)로 읽을 수 없습니다.
    @GetMapping("/http-only")
    public ResponseEntity<ApiResponse<String>> httpOnly() {
        ResponseCookie cookie = ResponseCookie.from("lockedCard", "script-cannot-read")
                .httpOnly(true)
                .build();
        return withCookie(cookie, "HttpOnly 쿠키를 발급했습니다: lockedCard");
    }

    // Secure: HTTPS 연결에서만 전송됩니다. http://localhost는 브라우저가 예외로 허용합니다.
    @GetMapping("/secure")
    public ResponseEntity<ApiResponse<String>> secure() {
        ResponseCookie cookie = ResponseCookie.from("httpsCard", "https-only")
                .secure(true)
                .build();
        return withCookie(cookie, "Secure 쿠키를 발급했습니다: httpsCard");
    }

    // SameSite=Strict: 다른 사이트에서 시작된 요청에는 실리지 않습니다.
    @GetMapping("/same-site")
    public ResponseEntity<ApiResponse<String>> sameSite() {
        ResponseCookie cookie = ResponseCookie.from("strictCard", "same-site-only")
                .sameSite("Strict")
                .build();
        return withCookie(cookie, "SameSite=Strict 쿠키를 발급했습니다: strictCard");
    }

    // Max-Age=30: 30초 뒤에 브라우저가 지웁니다.
    @GetMapping("/max-age")
    public ResponseEntity<ApiResponse<String>> maxAge() {
        ResponseCookie cookie = ResponseCookie.from("thirtySecondCard", "expires-soon")
                .maxAge(Duration.ofSeconds(30))
                .build();
        return withCookie(cookie, "Max-Age=30 쿠키를 발급했습니다: thirtySecondCard");
    }

    // Path=/lab/cookies: 이 경로 아래 요청에만 실립니다.
    @GetMapping("/path")
    public ResponseEntity<ApiResponse<String>> path() {
        ResponseCookie cookie = ResponseCookie.from("labCard", "lab-cookies-only")
                .path("/lab/cookies")
                .build();
        return withCookie(cookie, "Path=/lab/cookies 쿠키를 발급했습니다: labCard");
    }

    // 지금 요청에 실려 온 쿠키를 이름=값 목록으로 돌려줍니다.
    @GetMapping
    public ApiResponse<List<String>> receivedCookies(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return ApiResponse.ok(List.of());
        }
        List<String> result = Arrays.stream(cookies)
                .map(cookie -> cookie.getName() + "=" + cookie.getValue())
                .toList();
        return ApiResponse.ok(result);
    }

    private ResponseEntity<ApiResponse<String>> withCookie(ResponseCookie cookie, String message) {
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(ApiResponse.ok(message));
    }
}
