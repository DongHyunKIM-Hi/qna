package com.example.qna.service;

import com.example.qna.domain.Member;
import com.example.qna.domain.Role;
import com.example.qna.dto.MemberResponse;
import com.example.qna.dto.SignupRequest;
import com.example.qna.exception.DuplicateEmailException;
import com.example.qna.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final MemberRepository memberRepository;

    @Transactional
    public MemberResponse signup(SignupRequest request) {
        if (memberRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateEmailException("이미 가입된 이메일입니다: " + request.getEmail());
        }
        // 비밀번호를 받은 그대로 저장합니다. 지금은 일부러 이렇게 둡니다.
        Member member = new Member(
                request.getEmail(), request.getNickname(), request.getPassword(), Role.USER);
        memberRepository.save(member);
        return new MemberResponse(member);
    }
}
