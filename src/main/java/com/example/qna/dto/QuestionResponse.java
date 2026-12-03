package com.example.qna.dto;

import com.example.qna.domain.Question;
import java.time.LocalDateTime;
import lombok.Getter;

@Getter
public class QuestionResponse {

    private final Long id;
    private final String title;
    private final String content;
    private final boolean secret;
    private final String authorNickname;
    private final LocalDateTime createdAt;

    public QuestionResponse(Question question) {
        this.id = question.getId();
        this.title = question.getTitle();
        this.content = question.getContent();
        this.secret = question.isSecret();
        this.authorNickname = question.getAuthor().getNickname();
        this.createdAt = question.getCreatedAt();
    }
}
