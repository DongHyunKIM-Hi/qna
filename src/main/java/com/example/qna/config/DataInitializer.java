package com.example.qna.config;

import com.example.qna.domain.Member;
import com.example.qna.domain.Question;
import com.example.qna.domain.Role;
import com.example.qna.repository.MemberRepository;
import com.example.qna.repository.QuestionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

// 비어 있는 테이블에 실습용 데이터를 넣습니다.
// 번호가 교안 예시와 같아야 하므로 넣는 순서를 바꾸지 않습니다.
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final MemberRepository memberRepository;
    private final QuestionRepository questionRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        // 이미 데이터가 있으면 넣지 않습니다. 서버가 여러 대면 먼저 켜진 서버가 넣어 둔 것을 함께 씁니다.
        if (memberRepository.count() > 0) {
            return;
        }
        // 회원 1 = 관리자, 회원 2·3 = 일반 회원
        // 비밀번호는 가입할 때와 같은 방식으로 바꿔서 넣습니다.
        memberRepository.save(new Member("member1@example.com", "관리자",
                passwordEncoder.encode("admin1234"), Role.ADMIN));
        Member member2 = memberRepository.save(new Member("member2@example.com", "열공회원",
                passwordEncoder.encode("pass1234"), Role.USER));
        Member member3 = memberRepository.save(new Member("member3@example.com", "새싹회원",
                passwordEncoder.encode("pass1234"), Role.USER));

        // 질문 1: 회원 2의 공개 질문
        questionRepository.save(new Question(
                "JPA 지연 로딩과 즉시 로딩은 어떻게 다른가요",
                "연관관계에 fetch 옵션을 줄 때 LAZY와 EAGER 중 무엇을 기본으로 둬야 하는지 알고 싶습니다.",
                false, member2));

        // 질문 2: 회원 2의 비밀 질문
        questionRepository.save(new Question(
                "수료 후 진로 상담 질문입니다",
                "개인 사정이 섞여 있어 비밀 질문으로 올립니다. 백엔드와 데이터 엔지니어 중 어느 쪽을 준비할지 고민입니다.",
                true, member2));

        // 질문 3: 회원 3의 공개 질문
        questionRepository.save(new Question(
                "@Transactional은 어디에 붙여야 하나요",
                "컨트롤러, 서비스, 리포지토리 중 어느 계층에 붙이는 것이 맞는지 알고 싶습니다.",
                false, member3));
    }
}
