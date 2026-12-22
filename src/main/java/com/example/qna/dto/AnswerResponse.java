package com.example.qna.dto;

import com.example.qna.domain.Answer;

public record AnswerResponse(Long id, String content, String authorNickname) {

    public static AnswerResponse from(Answer answer) {
        return new AnswerResponse(answer.getId(), answer.getContent(), answer.getAuthor().getNickname());
    }
}
