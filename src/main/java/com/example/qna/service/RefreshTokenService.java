package com.example.qna.service;

import com.example.qna.domain.RefreshToken;
import com.example.qna.exception.UnauthenticatedException;
import com.example.qna.repository.RefreshTokenRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// 재발급권을 만들고, 받은 재발급권이 누구의 것인지 확인합니다.
// 재발급권은 출입증과 달리 JWT가 아닙니다. 뜻 없는 무작위 글자이고, 서버가 DB에 적어 두고 확인합니다.
@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    // 재발급권은 14일 동안 쓸 수 있습니다.
    private static final long VALID_DAYS = 14;

    private final RefreshTokenRepository refreshTokenRepository;
    private final SecureRandom secureRandom = new SecureRandom();

    // 새 재발급권을 만들어 원문을 돌려줍니다. DB에는 해시만 적습니다.
    @Transactional
    public String issue(Long memberId) {
        String raw = generate();
        refreshTokenRepository.save(
                new RefreshToken(memberId, hash(raw), LocalDateTime.now().plusDays(VALID_DAYS)));
        return raw;
    }

    // 받은 재발급권이 누구의 것인지 찾습니다. 없거나 만료되었으면 401입니다.
    @Transactional(readOnly = true)
    public Long findMemberId(String raw) {
        RefreshToken token = refreshTokenRepository.findByTokenHash(hash(raw))
                .orElseThrow(() -> new UnauthenticatedException("재발급권이 올바르지 않습니다"));
        if (token.isExpired()) {
            throw new UnauthenticatedException("재발급권이 만료되었습니다");
        }
        return token.getMemberId();
    }

    // 32바이트 무작위 값을 만들어, 요청 본문에 그대로 실을 수 있는 글자로 바꿉니다.
    private String generate() {
        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    // 원문을 SHA-256 해시로 바꿉니다. 같은 원문은 늘 같은 해시가 되므로, 해시로 DB에서 찾을 수 있습니다.
    private String hash(String raw) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(raw.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
