package com.example.qna.jwt;

import org.springframework.boot.context.properties.ConfigurationProperties;

// application.yml 의 jwt 아래 값을 담습니다.
// access-token-seconds 처럼 줄표로 쓴 이름은 accessTokenSeconds 로 들어옵니다.
@ConfigurationProperties(prefix = "jwt")
public record JwtProperties(String secret, String issuer, long accessTokenSeconds) {
}
