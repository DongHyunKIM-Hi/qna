package com.example.qna.controller;

import com.example.qna.dto.ApiResponse;
import com.example.qna.dto.LoginRequest;
import com.example.qna.dto.MemberResponse;
import com.example.qna.dto.SignupRequest;
import com.example.qna.exception.UnauthenticatedException;
import com.example.qna.security.MemberUserDetails;
import com.example.qna.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.session.SessionAuthenticationStrategy;
import org.springframework.security.web.context.SecurityContextRepository;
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
    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository;
    private final SessionAuthenticationStrategy sessionAuthenticationStrategy;

    @PostMapping("/signup")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<MemberResponse> signup(@Valid @RequestBody SignupRequest request) {
        return ApiResponse.ok(authService.signup(request));
    }

    @PostMapping("/login")
    public ApiResponse<MemberResponse> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest, HttpServletResponse httpResponse) {

        Authentication authentication;
        try {
            // 비밀번호 비교는 더 이상 우리가 하지 않습니다. 시큐리티에게 묻습니다.
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));
        } catch (AuthenticationException e) {
            // 없는 이메일이든 틀린 비밀번호든 같은 메시지입니다.
            throw new UnauthenticatedException("이메일 또는 비밀번호가 맞지 않습니다");
        }

        // 세션 번호표를 새로 발급합니다. 로그인 전에 쓰던 번호표는 여기서 버려집니다.
        // 세션에 무언가를 저장하기 전에 불러야, 새 번호표 쪽에 신원이 담깁니다.
        sessionAuthenticationStrategy.onAuthentication(authentication, httpRequest, httpResponse);

        // 확인한 결과를 이번 요청에 담고,
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        // 세션에도 저장합니다. 이 줄을 빼면 다음 요청에서 사라집니다.
        securityContextRepository.saveContext(context, httpRequest, httpResponse);

        MemberUserDetails principal = (MemberUserDetails) authentication.getPrincipal();
        log.info("[AuthController] 로그인 성공 memberId={}", principal.getMemberId());
        return ApiResponse.ok(authService.findMember(principal.getMemberId()));
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(HttpServletRequest httpRequest) {
        HttpSession session = httpRequest.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        SecurityContextHolder.clearContext();
    }
}
