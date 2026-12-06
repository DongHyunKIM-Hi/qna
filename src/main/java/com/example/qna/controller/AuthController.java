package com.example.qna.controller;

import com.example.qna.config.SessionConst;
import com.example.qna.domain.Member;
import com.example.qna.dto.ApiResponse;
import com.example.qna.dto.LoginRequest;
import com.example.qna.dto.MemberResponse;
import com.example.qna.dto.SignupRequest;
import com.example.qna.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/signup")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<MemberResponse> signup(@Valid @RequestBody SignupRequest request) {
        return ApiResponse.ok(authService.signup(request));
    }

    // 신원을 한 번 확인하고, 그 결과를 세션 보관함에 넣습니다.
    @PostMapping("/login")
    public ApiResponse<MemberResponse> login(
            @Valid @RequestBody LoginRequest request, HttpServletRequest httpRequest) {
        Member member = authService.login(request);

        // 여기서 세션이 처음 만들어지고, 응답에 Set-Cookie가 붙습니다.
        HttpSession session = httpRequest.getSession();
        session.setAttribute(SessionConst.LOGIN_MEMBER_ID, member.getId());
        log.info("[AuthController] 로그인 성공 memberId={} sessionId={}", member.getId(), session.getId());

        return ApiResponse.ok(new MemberResponse(member));
    }

    // 칸 자체를 버립니다. 같은 번호표를 다시 내밀어도 열 칸이 없습니다.
    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(HttpServletRequest httpRequest) {
        HttpSession session = httpRequest.getSession(false);
        if (session != null) {
            log.info("[AuthController] 로그아웃 sessionId={}", session.getId());
            session.invalidate();
        }
    }
}
