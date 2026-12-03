package com.example.qna.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;

// PATCH 요청이라 바꾸고 싶은 값만 담아 보냅니다.
@Getter
@NoArgsConstructor
public class QuestionUpdateRequest {

    private String title;

    private String content;
}
