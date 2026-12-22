package com.example.qna.service;

import com.example.qna.domain.Answer;
import com.example.qna.domain.Member;
import com.example.qna.dto.AnswerCreateRequest;
import com.example.qna.dto.AnswerResponse;
import com.example.qna.event.AnswerCreatedEvent;
import com.example.qna.exception.NotFoundException;
import com.example.qna.repository.AnswerRepository;
import com.example.qna.repository.MemberRepository;
import com.example.qna.repository.QuestionRepository;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AnswerService {

    private final AnswerRepository answerRepository;
    private final QuestionRepository questionRepository;
    private final MemberRepository memberRepository;
    private final QuestionService questionService;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public AnswerResponse create(Long questionId, Long memberId, AnswerCreateRequest request) {
        // 볼 수 없는 질문에는 답변도 달 수 없습니다. 권한 검사는 getQuestion 이 합니다.
        questionService.getQuestion(questionId, memberId);
        Member author = memberRepository.findById(memberId)
                .orElseThrow(() -> new NotFoundException("회원을 찾을 수 없습니다: " + memberId));
        Answer answer = answerRepository.save(new Answer(
                request.content(), questionRepository.getReferenceById(questionId), author));
        AnswerResponse response = AnswerResponse.from(answer);
        // 답변이 달렸다는 사실만 알립니다. 누구에게 어떻게 보낼지는 듣는 쪽이 정합니다.
        eventPublisher.publishEvent(new AnswerCreatedEvent(questionId, response));
        return response;
    }

    @Transactional(readOnly = true)
    public List<AnswerResponse> getAnswers(Long questionId, Long memberId) {
        questionService.getQuestion(questionId, memberId);
        return answerRepository.findAllByQuestionIdOrderById(questionId).stream()
                .map(AnswerResponse::from)
                .toList();
    }

    // 여러 질문의 답변을 한 번에 읽어 질문 번호별로 묶습니다.
    @Transactional(readOnly = true)
    public Map<Long, List<AnswerResponse>> getAnswersByQuestion(List<Long> questionIds) {
        return answerRepository.findAllByQuestionIdInOrderById(questionIds).stream()
                .collect(Collectors.groupingBy(answer -> answer.getQuestion().getId(),
                        Collectors.mapping(AnswerResponse::from, Collectors.toList())));
    }

    // 마지막으로 받은 답변(lastId) 뒤에 달린 답변만 돌려줍니다. 0 이면 전부입니다.
    @Transactional(readOnly = true)
    public List<AnswerResponse> getAnswersAfter(Long questionId, Long lastId) {
        return answerRepository.findAllByQuestionIdAndIdGreaterThanOrderById(questionId, lastId).stream()
                .map(AnswerResponse::from)
                .toList();
    }
}
