package com.example.qna.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.stereotype.Component;

// 출입증(JWT) 발급기입니다. 출입증을 만들고(도장 찍기), 받은 출입증을 확인합니다(도장 대조).
@Component
public class JwtProvider {

    private final SecretKey key;
    private final String issuer;
    private final long accessTokenSeconds;

    public JwtProvider(JwtProperties properties) {
        // 비밀키 글자를 바이트로 바꿔 HMAC 키를 만듭니다. 도장은 이 키로 찍습니다.
        // 32바이트(256비트)보다 짧으면 여기서 WeakKeyException 이 납니다.
        this.key = Keys.hmacShaKeyFor(properties.secret().getBytes(StandardCharsets.UTF_8));
        this.issuer = properties.issuer();
        this.accessTokenSeconds = properties.accessTokenSeconds();
    }

    // 회원 번호와 역할을 적은 출입증을 만듭니다.
    public String createAccessToken(Long memberId, String role) {
        Instant now = Instant.now();
        return Jwts.builder()
                .issuer(issuer)                                              // iss: 누가 발급했나
                .subject(String.valueOf(memberId))                           // sub: 누구의 출입증인가
                .claim("role", role)                                         // 우리가 정한 항목: 역할
                .issuedAt(Date.from(now))                                    // iat: 언제 발급했나
                .expiration(Date.from(now.plusSeconds(accessTokenSeconds)))  // exp: 언제까지 쓸 수 있나
                .signWith(key, Jwts.SIG.HS256)                               // 비밀키로 도장을 찍습니다
                .compact();
    }

    // 도장·발급자·만료를 확인하고, 출입증에 적힌 내용을 돌려줍니다.
    // 하나라도 맞지 않으면 JwtException 의 한 종류가 납니다.
    public Claims parse(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .requireIssuer(issuer)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public long getAccessTokenSeconds() {
        return accessTokenSeconds;
    }
}
