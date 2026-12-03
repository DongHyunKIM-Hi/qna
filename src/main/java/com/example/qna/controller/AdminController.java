package com.example.qna.controller;

import com.example.qna.dto.ApiResponse;
import com.example.qna.dto.MemberResponse;
import com.example.qna.interceptor.AdminOnly;
import com.example.qna.service.MemberService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// 관리자 회원 목록입니다. @AdminOnly가 붙어 인터셉터가 막습니다.
@AdminOnly
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final MemberService memberService;

    @GetMapping("/members")
    public ApiResponse<List<MemberResponse>> getMembers() {
        return ApiResponse.ok(memberService.getMembers());
    }
}
