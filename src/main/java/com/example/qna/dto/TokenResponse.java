package com.example.qna.dto;

import lombok.Getter;

// 로그인에 성공하면 돌려주는 출입증입니다.
@Getter
public class TokenResponse {

    private final String accessToken;
    // 출입증을 Authorization 헤더에 실을 때 앞에 붙이는 말입니다.
    private final String tokenType = "Bearer";
    // 출입증을 몇 초 동안 쓸 수 있는지 알려 줍니다.
    private final long expiresIn;

    public TokenResponse(String accessToken, long expiresIn) {
        this.accessToken = accessToken;
        this.expiresIn = expiresIn;
    }
}
