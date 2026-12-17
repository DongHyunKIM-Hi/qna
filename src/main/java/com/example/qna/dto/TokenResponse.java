package com.example.qna.dto;

import lombok.Getter;

// 로그인에 성공하면 돌려주는 출입증과 재발급권입니다.
@Getter
public class TokenResponse {

    private final String accessToken;
    // 출입증이 만료되면 이것을 내고 새 출입증을 받습니다.
    private final String refreshToken;
    // 출입증을 Authorization 헤더에 실을 때 앞에 붙이는 말입니다.
    private final String tokenType = "Bearer";
    // 출입증을 몇 초 동안 쓸 수 있는지 알려 줍니다.
    private final long expiresIn;

    public TokenResponse(String accessToken, String refreshToken, long expiresIn) {
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
        this.expiresIn = expiresIn;
    }
}
