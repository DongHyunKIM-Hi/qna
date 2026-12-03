package com.example.qna.controller;

import com.example.qna.dto.ApiResponse;
import com.example.qna.dto.QuestionCreateRequest;
import com.example.qna.dto.QuestionResponse;
import com.example.qna.dto.QuestionSummaryResponse;
import com.example.qna.dto.QuestionUpdateRequest;
import com.example.qna.service.QuestionService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

// 요청한 사람이 X-Member-Id 헤더에 자기 번호를 적어 스스로 밝힙니다.
// 서버는 그 번호를 확인할 방법이 없고, 적힌 대로 믿습니다.
@RestController
@RequestMapping("/api/questions")
@RequiredArgsConstructor
public class QuestionController {

    private final QuestionService questionService;

    @GetMapping
    public ApiResponse<List<QuestionSummaryResponse>> getQuestions() {
        return ApiResponse.ok(questionService.getQuestions());
    }

    @GetMapping("/{id}")
    public ApiResponse<QuestionResponse> getQuestion(
            @PathVariable Long id,
            @RequestHeader(value = "X-Member-Id", required = false) Long memberId) {
        return ApiResponse.ok(questionService.getQuestion(id, memberId));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<QuestionResponse> createQuestion(
            @RequestHeader("X-Member-Id") Long memberId,
            @Valid @RequestBody QuestionCreateRequest request) {
        return ApiResponse.ok(questionService.create(memberId, request));
    }

    @PatchMapping("/{id}")
    public ApiResponse<QuestionResponse> updateQuestion(
            @PathVariable Long id,
            @RequestHeader("X-Member-Id") Long memberId,
            @RequestBody QuestionUpdateRequest request) {
        return ApiResponse.ok(questionService.update(id, memberId, request));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteQuestion(
            @PathVariable Long id,
            @RequestHeader("X-Member-Id") Long memberId) {
        questionService.delete(id, memberId);
    }
}
