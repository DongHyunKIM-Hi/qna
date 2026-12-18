package com.example.qna.event;

// "회원이 가입했다"는 사실을 담는 이벤트입니다. 이미 일어난 일이므로 이름을 과거형으로 짓습니다.
public record MemberSignedUpEvent(Long memberId, String email, String nickname) {
}
