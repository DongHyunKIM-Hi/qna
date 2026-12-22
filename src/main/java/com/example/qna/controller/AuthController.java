package com.example.qna.controller;

import com.example.qna.annotation.LoginMemberId;
import com.example.qna.dto.ApiResponse;
import com.example.qna.dto.LoginRequest;
import com.example.qna.dto.MemberResponse;
import com.example.qna.dto.RefreshRequest;
import com.example.qna.dto.SignupRequest;
import com.example.qna.dto.TokenResponse;
import com.example.qna.exception.UnauthenticatedException;
import com.example.qna.jwt.JwtProvider;
import com.example.qna.security.MemberUserDetails;
import com.example.qna.service.AuthService;
import com.example.qna.service.RefreshTokenService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.GetMapping;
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
    private final RefreshTokenService refreshTokenService;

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
        // 출입증과 함께 재발급권도 줍니다. 재발급권은 서버가 DB에 적어 둡니다.
        String refreshToken = refreshTokenService.issue(principal.getMemberId());
        log.info("[AuthController] 로그인 성공 memberId={} — 출입증·재발급권 발급", principal.getMemberId());
        return ApiResponse.ok(new TokenResponse(accessToken, refreshToken, jwtProvider.getAccessTokenSeconds()));
    }

    // 재발급권을 내면 새 출입증을 줍니다. 출입증이 만료된 뒤에 부르므로 출입증은 보지 않습니다.
    // 낸 재발급권은 폐기하고, 새 재발급권을 함께 돌려줍니다.
    @PostMapping("/refresh")
    public ApiResponse<TokenResponse> refresh(@Valid @RequestBody RefreshRequest request) {
        RefreshTokenService.Rotation rotation = refreshTokenService.rotate(request.getRefreshToken());
        // 역할은 DB에서 다시 읽습니다. 그사이 역할이 바뀌었으면 새 출입증에는 바뀐 역할이 적힙니다.
        MemberResponse member = authService.findMember(rotation.memberId());
        String accessToken = jwtProvider.createAccessToken(rotation.memberId(), member.getRole().name());
        log.info("[AuthController] 출입증 재발급 memberId={} — 재발급권도 새것으로", rotation.memberId());
        return ApiResponse.ok(new TokenResponse(accessToken, rotation.refreshToken(), jwtProvider.getAccessTokenSeconds()));
    }

    // 게이트웨이가 "이 출입증이 맞나요?" 하고 묻는 주소입니다. 맞으면 회원 번호를 헤더에 적어 204 로 답합니다.
    @GetMapping("/verify")
    public ResponseEntity<Void> verify(@LoginMemberId Long memberId) {
        if (memberId == null) {
            throw new UnauthenticatedException("로그인이 필요합니다");
        }
        return ResponseEntity.noContent()
                .header("X-Member-Id", String.valueOf(memberId))
                .build();
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@Valid @RequestBody RefreshRequest request) {
        // 재발급권을 폐기합니다. 출입증은 서버가 적어 두지 않았으므로 폐기할 방법이 없습니다.
        // 그래서 이미 나간 출입증은 남은 시간 동안 그대로 통합니다. 출입증 수명을 짧게 두는 이유입니다.
        refreshTokenService.revoke(request.getRefreshToken());
        log.info("[AuthController] 로그아웃 — 재발급권 폐기");
    }
}
