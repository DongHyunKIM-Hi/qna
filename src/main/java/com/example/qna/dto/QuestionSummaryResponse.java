package com.example.qna.dto;

import com.example.qna.domain.Question;
import java.time.LocalDateTime;
import lombok.Getter;

@Getter
public class QuestionSummaryResponse {

    private final Long id;
    private final String title;
    private final LocalDateTime createdAt;

    public QuestionSummaryResponse(Question question) {
        this.id = question.getId();
        this.title = question.getTitle();
        this.createdAt = question.getCreatedAt();
    }
}
