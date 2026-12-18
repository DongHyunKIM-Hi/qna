package com.example.qna.service;

import com.example.qna.domain.Member;
import com.example.qna.domain.Role;
import com.example.qna.dto.MemberResponse;
import com.example.qna.dto.SignupRequest;
import com.example.qna.event.MemberSignedUpEvent;
import com.example.qna.exception.DuplicateEmailException;
import com.example.qna.exception.UnauthenticatedException;
import com.example.qna.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;
    private final ApplicationEventPublisher eventPublisher;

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
        // 메일을 직접 보내지 않고, "가입했다"는 사실만 알립니다. 무엇을 할지는 듣는 쪽이 정합니다.
        eventPublisher.publishEvent(new MemberSignedUpEvent(member.getId(), member.getEmail(), member.getNickname()));
        return new MemberResponse(member);
    }

    @Transactional(readOnly = true)
    public MemberResponse findMember(Long memberId) {
        return memberRepository.findById(memberId)
                .map(MemberResponse::new)
                .orElseThrow(() -> new UnauthenticatedException("회원을 찾을 수 없습니다"));
    }
}
