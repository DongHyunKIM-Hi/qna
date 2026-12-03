package com.example.qna.controller;

import com.example.qna.dto.ApiResponse;
import com.example.qna.dto.MemberResponse;
import com.example.qna.service.MemberService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// 관리자 회원 목록입니다. 아직 아무도 막지 않아 누구나 호출할 수 있습니다.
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
