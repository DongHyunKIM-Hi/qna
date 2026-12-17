package com.example.qna.jwt;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.security.SignatureException;
import io.jsonwebtoken.security.WeakKeyException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import org.junit.jupiter.api.Test;

// 발급기만 따로 시험합니다. 스프링을 띄우지 않고, DB도 쓰지 않습니다.
class JwtProviderTest {

    private static final String SECRET = "qna-class-secret-key-for-teaching-only-0123456789";

    private final JwtProvider provider = new JwtProvider(new JwtProperties(SECRET, "qna", 1800));

    @Test
    void 출입증은_점으로_나뉜_세_조각이다() {
        String token = provider.createAccessToken(2L, "USER");
        String[] parts = token.split("\\.");

        System.out.println("출입증: " + token);
        System.out.println("머리  : " + decode(parts[0]));
        System.out.println("몸통  : " + decode(parts[1]));

        assertThat(parts).hasSize(3);
        Claims claims = provider.parse(token);
        assertThat(claims.getSubject()).isEqualTo("2");
        assertThat(claims.get("role", String.class)).isEqualTo("USER");
    }

    @Test
    void 내용을_고치면_도장이_맞지_않는다() {
        String token = provider.createAccessToken(2L, "USER");
        String[] parts = token.split("\\.");
        // 가운데 조각의 USER 를 ADMIN 으로 고치고, 도장은 원래 것을 그대로 붙입니다.
        String forgedBody = decode(parts[1]).replace("USER", "ADMIN");
        String forged = parts[0] + "." + encode(forgedBody) + "." + parts[2];

        assertThatThrownBy(() -> provider.parse(forged)).isInstanceOf(SignatureException.class);
    }

    @Test
    void 다른_비밀키로_찍은_도장은_통과하지_못한다() {
        JwtProvider other = new JwtProvider(
                new JwtProperties("another-secret-key-that-is-long-enough-0123456789", "qna", 1800));
        String token = other.createAccessToken(2L, "ADMIN");

        assertThatThrownBy(() -> provider.parse(token)).isInstanceOf(SignatureException.class);
    }

    @Test
    void 만료된_출입증은_통과하지_못한다() {
        // 쓸 수 있는 시간을 -60초로 주면, 만들 때부터 이미 1분 전에 만료된 출입증이 됩니다.
        JwtProvider expired = new JwtProvider(new JwtProperties(SECRET, "qna", -60));
        String token = expired.createAccessToken(2L, "USER");

        assertThatThrownBy(() -> provider.parse(token)).isInstanceOf(ExpiredJwtException.class);
    }

    @Test
    void 짧은_비밀키는_처음부터_거부한다() {
        assertThatThrownBy(() -> new JwtProvider(new JwtProperties("short-key", "qna", 1800)))
                .isInstanceOf(WeakKeyException.class);
    }

    private String decode(String part) {
        return new String(Base64.getUrlDecoder().decode(part), StandardCharsets.UTF_8);
    }

    private String encode(String text) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(text.getBytes(StandardCharsets.UTF_8));
    }
}
