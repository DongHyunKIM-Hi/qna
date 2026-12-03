package com.example.qna.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class QuestionCreateRequest {

    @NotBlank(message = "제목은 비울 수 없습니다")
    private String title;

    @NotBlank(message = "내용은 비울 수 없습니다")
    private String content;

    private boolean secret;
}
