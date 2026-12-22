package com.example.qna.controller;

import com.example.qna.annotation.LoginMemberId;
import com.example.qna.draft.DraftClient;
import com.example.qna.draft.DraftPiece;
import com.example.qna.dto.QuestionResponse;
import com.example.qna.service.QuestionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

// AI 가 쓰는 답변 초안을 조각이 도착하는 대로 손님에게 흘려보냅니다. AI 를 부르면 돈이 들므로 로그인한 사람만 씁니다.
@Slf4j
@RestController
@RequiredArgsConstructor
public class DraftController {

    private final QuestionService questionService;
    private final DraftClient draftClient;

    @PostMapping(value = "/api/questions/{id}/draft", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<DraftPiece>> writeDraft(@PathVariable Long id, @LoginMemberId Long memberId) {
        QuestionResponse question = questionService.getQuestion(id, memberId);
        return draftClient.write(question)
                .map(piece -> event("piece", piece.text()))
                .concatWithValues(event("done", ""))
                // 조각을 보내기 시작한 뒤에는 상태 코드를 바꿀 수 없습니다. 실패도 이벤트로 알려 줍니다.
                .onErrorResume(e -> {
                    log.warn("[DraftController] 초안을 다 받지 못했습니다. 이유: {}", e.getClass().getSimpleName());
                    return Flux.just(event("failed", "초안을 다 쓰지 못했습니다"));
                });
    }

    private ServerSentEvent<DraftPiece> event(String name, String text) {
        return ServerSentEvent.builder(new DraftPiece(text)).event(name).build();
    }
}
