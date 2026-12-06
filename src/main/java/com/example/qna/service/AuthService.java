package com.example.qna.service;

import com.example.qna.domain.Member;
import com.example.qna.domain.Role;
import com.example.qna.dto.MemberResponse;
import com.example.qna.dto.LoginRequest;
import com.example.qna.dto.SignupRequest;
import com.example.qna.exception.DuplicateEmailException;
import com.example.qna.exception.UnauthenticatedException;
import com.example.qna.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public MemberResponse signup(SignupRequest request) {
        if (memberRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateEmailException("이미 가입된 이메일입니다: " + request.getEmail());
        }
        // 받은 비밀번호를 그대로 저장하지 않습니다.
        Member member = new Member(
                request.getEmail(), request.getNickname(),
                passwordEncoder.encode(request.getPassword()), Role.USER);
        memberRepository.save(member);
        return new MemberResponse(member);
    }

    // 이메일과 비밀번호를 확인하고, 맞으면 그 회원을 돌려줍니다.
    // 세션에 무엇을 담을지는 여기서 정하지 않습니다. 그것은 웹 쪽 일입니다.
    @Transactional(readOnly = true)
    public Member login(LoginRequest request) {
        Member member = memberRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new UnauthenticatedException("이메일 또는 비밀번호가 맞지 않습니다"));
        if (!member.matches(request.getPassword(), passwordEncoder)) {
            // 없는 이메일일 때와 같은 메시지입니다. 어느 쪽이 틀렸는지 알려 주지 않습니다.
            throw new UnauthenticatedException("이메일 또는 비밀번호가 맞지 않습니다");
        }
        return member;
    }
}
