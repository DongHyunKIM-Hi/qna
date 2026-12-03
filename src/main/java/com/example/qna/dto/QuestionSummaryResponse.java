package com.example.qna.dto;

import com.example.qna.domain.Question;
import java.time.LocalDateTime;
import lombok.Getter;

@Getter
public class QuestionSummaryResponse {

    private final Long id;
    private final String title;
    private final boolean secret;
    private final String authorNickname;
    private final LocalDateTime createdAt;

    public QuestionSummaryResponse(Question question) {
        this.id = question.getId();
        // 비밀 질문은 목록에서 제목을 가립니다. 존재만 보입니다.
        this.title = question.isSecret() ? "비밀 질문입니다" : question.getTitle();
        this.secret = question.isSecret();
        this.authorNickname = question.getAuthor().getNickname();
        this.createdAt = question.getCreatedAt();
    }
}
