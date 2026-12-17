package com.example.qna.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

// 재발급권(Refresh Token)을 DB에 적어 둡니다.
// 원문은 적지 않고, 원문을 SHA-256 으로 바꾼 값(해시)만 적습니다.
// DB가 새어도 해시로는 원문 재발급권을 알아낼 수 없습니다.
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RefreshToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 누구의 재발급권인지 적습니다.
    @Column(nullable = false)
    private Long memberId;

    @Column(nullable = false, unique = true)
    private String tokenHash;

    @Column(nullable = false)
    private LocalDateTime expiresAt;

    // 한 번 쓴 재발급권, 로그아웃한 재발급권에 표시합니다. 표시된 재발급권으로는 출입증을 받을 수 없습니다.
    @Column(nullable = false)
    private boolean revoked;

    public RefreshToken(Long memberId, String tokenHash, LocalDateTime expiresAt) {
        this.memberId = memberId;
        this.tokenHash = tokenHash;
        this.expiresAt = expiresAt;
    }

    public void revoke() {
        this.revoked = true;
    }

    public boolean isExpired() {
        return expiresAt.isBefore(LocalDateTime.now());
    }
}
