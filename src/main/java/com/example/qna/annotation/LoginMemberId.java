package com.example.qna.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

// 컨트롤러 메서드의 파라미터에 붙이면 시큐리티가 확인한 신원에서 회원 번호를 꺼내 줍니다.
// 로그인하지 않았으면 null이 들어옵니다.
@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
public @interface LoginMemberId {
}
