package com.example.qna.dto;

import jakarta.validation.constraints.NotBlank;

public record AnswerCreateRequest(
        @NotBlank(message = "내용은 비울 수 없습니다") String content) {
}
