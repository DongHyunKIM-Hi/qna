package com.example.qna.controller;

import com.example.qna.annotation.LoginMemberId;
import com.example.qna.dto.AnswerCreateRequest;
import com.example.qna.dto.AnswerResponse;
import com.example.qna.dto.ApiResponse;
import com.example.qna.live.AnswerStreams;
import com.example.qna.service.AnswerService;
import com.example.qna.service.QuestionService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/api/questions/{questionId}/answers")
@RequiredArgsConstructor
public class AnswerController {

    private final AnswerService answerService;
    private final QuestionService questionService;
    private final AnswerStreams answerStreams;

    @GetMapping
    public ApiResponse<List<AnswerResponse>> getAnswers(
            @PathVariable Long questionId, @LoginMemberId Long memberId) {
        return ApiResponse.ok(answerService.getAnswers(questionId, memberId));
    }

    // 연결을 끊지 않고 두었다가, 새 답변이 달릴 때마다 흘려보냅니다.
    // Last-Event-ID 는 끊겼다 다시 붙은 브라우저가 "여기까지 받았습니다" 하고 적어 보내는 번호입니다. 처음이면 없습니다.
    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamAnswers(
            @PathVariable Long questionId, @LoginMemberId Long memberId,
            @RequestHeader(value = "Last-Event-ID", defaultValue = "0") Long lastId) {
        // 볼 수 없는 질문이면 여기서 예외가 나고, 연결을 열지 않습니다.
        questionService.getQuestion(questionId, memberId);
        SseEmitter emitter = answerStreams.open(questionId);
        // 아직 받지 못한 답변부터 보냅니다. 그 뒤로는 새 답변이 달릴 때 AnswerListener 가 보냅니다.
        answerService.getAnswersAfter(questionId, lastId).forEach(answer -> answerStreams.send(emitter, answer));
        return emitter;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<AnswerResponse> createAnswer(
            @PathVariable Long questionId, @LoginMemberId Long memberId,
            @Valid @RequestBody AnswerCreateRequest request) {
        return ApiResponse.ok(answerService.create(questionId, memberId, request));
    }
}
