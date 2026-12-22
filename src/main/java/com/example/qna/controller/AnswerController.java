package com.example.qna.controller;

import com.example.qna.annotation.LoginMemberId;
import com.example.qna.dto.AnswerCreateRequest;
import com.example.qna.dto.AnswerResponse;
import com.example.qna.dto.ApiResponse;
import com.example.qna.service.AnswerService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/questions/{questionId}/answers")
@RequiredArgsConstructor
public class AnswerController {

    private final AnswerService answerService;

    @GetMapping
    public ApiResponse<List<AnswerResponse>> getAnswers(
            @PathVariable Long questionId, @LoginMemberId Long memberId) {
        return ApiResponse.ok(answerService.getAnswers(questionId, memberId));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<AnswerResponse> createAnswer(
            @PathVariable Long questionId, @LoginMemberId Long memberId,
            @Valid @RequestBody AnswerCreateRequest request) {
        return ApiResponse.ok(answerService.create(questionId, memberId, request));
    }
}
