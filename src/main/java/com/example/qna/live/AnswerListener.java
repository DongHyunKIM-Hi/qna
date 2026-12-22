package com.example.qna.live;

import com.example.qna.event.AnswerCreatedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

// 답변이 달렸다는 이벤트를 듣고, 그 질문을 보고 있는 손님들에게 보냅니다.
@Component
@RequiredArgsConstructor
public class AnswerListener {

    private final AnswerStreams answerStreams;

    // 답변이 DB 에 커밋된 뒤에 부릅니다. 저장되지 않은 답변을 손님에게 보내지 않기 위해서입니다.
    @TransactionalEventListener
    public void onAnswerCreated(AnswerCreatedEvent event) {
        answerStreams.sendToAll(event.questionId(), event.answer());
    }
}
