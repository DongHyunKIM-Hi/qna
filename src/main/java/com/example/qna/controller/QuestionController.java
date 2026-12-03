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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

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
    public ApiResponse<QuestionResponse> getQuestion(@PathVariable Long id) {
        return ApiResponse.ok(questionService.getQuestion(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<QuestionResponse> createQuestion(
            @Valid @RequestBody QuestionCreateRequest request) {
        return ApiResponse.ok(questionService.create(request));
    }

    @PatchMapping("/{id}")
    public ApiResponse<QuestionResponse> updateQuestion(
            @PathVariable Long id,
            @RequestBody QuestionUpdateRequest request) {
        return ApiResponse.ok(questionService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteQuestion(@PathVariable Long id) {
        questionService.delete(id);
    }
}
