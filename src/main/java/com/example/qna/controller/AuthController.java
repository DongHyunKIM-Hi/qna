package com.example.qna.controller;

import com.example.qna.dto.ApiResponse;
import com.example.qna.dto.LoginRequest;
import com.example.qna.dto.MemberResponse;
import com.example.qna.dto.SignupRequest;
import com.example.qna.dto.TokenResponse;
import com.example.qna.exception.UnauthenticatedException;
import com.example.qna.jwt.JwtProvider;
import com.example.qna.security.MemberUserDetails;
import com.example.qna.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.AuthenticationException;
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
    private final JwtProvider jwtProvider;

    @PostMapping("/signup")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<MemberResponse> signup(@Valid @RequestBody SignupRequest request) {
        return ApiResponse.ok(authService.signup(request));
    }

    @PostMapping("/login")
    public ApiResponse<TokenResponse> login(@Valid @RequestBody LoginRequest request) {

        Authentication authentication;
        try {
            // 비밀번호 비교는 더 이상 우리가 하지 않습니다. 시큐리티에게 묻습니다.
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));
        } catch (AuthenticationException e) {
            // 없는 이메일이든 틀린 비밀번호든 같은 메시지입니다.
            throw new UnauthenticatedException("이메일 또는 비밀번호가 맞지 않습니다");
        }

        // 세션에 신원을 저장하지 않습니다. 대신 신원을 적은 출입증을 만들어 돌려줍니다.
        // 서버는 이 출입증을 어디에도 적어 두지 않습니다.
        MemberUserDetails principal = (MemberUserDetails) authentication.getPrincipal();
        String accessToken = jwtProvider.createAccessToken(principal.getMemberId(), principal.getRole());
        log.info("[AuthController] 로그인 성공 memberId={} — 출입증 발급", principal.getMemberId());
        return ApiResponse.ok(new TokenResponse(accessToken, jwtProvider.getAccessTokenSeconds()));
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
