package com.example.qna.service;

import com.example.qna.domain.Answer;
import com.example.qna.domain.Member;
import com.example.qna.dto.AnswerCreateRequest;
import com.example.qna.dto.AnswerResponse;
import com.example.qna.exception.NotFoundException;
import com.example.qna.repository.AnswerRepository;
import com.example.qna.repository.MemberRepository;
import com.example.qna.repository.QuestionRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AnswerService {

    private final AnswerRepository answerRepository;
    private final QuestionRepository questionRepository;
    private final MemberRepository memberRepository;
    private final QuestionService questionService;

    @Transactional
    public AnswerResponse create(Long questionId, Long memberId, AnswerCreateRequest request) {
        // 볼 수 없는 질문에는 답변도 달 수 없습니다. 권한 검사는 getQuestion 이 합니다.
        questionService.getQuestion(questionId, memberId);
        Member author = memberRepository.findById(memberId)
                .orElseThrow(() -> new NotFoundException("회원을 찾을 수 없습니다: " + memberId));
        Answer answer = answerRepository.save(new Answer(
                request.content(), questionRepository.getReferenceById(questionId), author));
        return AnswerResponse.from(answer);
    }

    @Transactional(readOnly = true)
    public List<AnswerResponse> getAnswers(Long questionId, Long memberId) {
        questionService.getQuestion(questionId, memberId);
        return answerRepository.findAllByQuestionIdOrderById(questionId).stream()
                .map(AnswerResponse::from)
                .toList();
    }
}
