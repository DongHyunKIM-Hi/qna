package com.example.qna.config;

import com.example.qna.domain.Member;
import com.example.qna.repository.MemberRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

// 이미 평문으로 저장되어 있는 비밀번호를 한 번 훑어 바꿔 줍니다.
// 평문은 되돌릴 수 없는 형태로 바꿀 수 있지만, 그 반대는 안 됩니다.
// 그래서 이런 옮기기는 평문일 때 딱 한 번만 할 수 있습니다.
@Slf4j
@Component
@Order(2)
@RequiredArgsConstructor
public class PlainPasswordMigration implements CommandLineRunner {

    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        List<Member> members = memberRepository.findAll();
        int changed = 0;
        for (Member member : members) {
            // 이미 바뀐 값은 {bcrypt} 처럼 방식 표시로 시작합니다.
            if (member.getPassword().startsWith("{")) {
                continue;
            }
            member.changePassword(passwordEncoder.encode(member.getPassword()));
            changed++;
        }
        log.info("[PlainPasswordMigration] 평문 비밀번호 {}건을 바꿨습니다", changed);
    }
}
