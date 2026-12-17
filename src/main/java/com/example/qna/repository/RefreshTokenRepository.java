package com.example.qna.repository;

import com.example.qna.domain.RefreshToken;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    Optional<RefreshToken> findByTokenHash(String tokenHash);

    // 한 회원의 살아 있는 재발급권을 한 번에 전부 폐기하고, 폐기한 개수를 돌려줍니다.
    @Modifying
    @Query("update RefreshToken r set r.revoked = true where r.memberId = :memberId and r.revoked = false")
    int revokeAllByMemberId(Long memberId);
}
