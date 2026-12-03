package com.example.qna.service;

import com.example.qna.domain.Question;
import com.example.qna.dto.QuestionCreateRequest;
import com.example.qna.dto.QuestionResponse;
import com.example.qna.dto.QuestionSummaryResponse;
import com.example.qna.dto.QuestionUpdateRequest;
import com.example.qna.exception.NotFoundException;
import com.example.qna.repository.QuestionRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class QuestionService {

    private final QuestionRepository questionRepository;

    @Transactional
    public QuestionResponse create(QuestionCreateRequest request) {
        Question question = new Question(request.getTitle(), request.getContent());
        questionRepository.save(question);
        return new QuestionResponse(question);
    }

    @Transactional(readOnly = true)
    public List<QuestionSummaryResponse> getQuestions() {
        return questionRepository.findAllByOrderByIdDesc().stream()
                .map(QuestionSummaryResponse::new)
                .toList();
    }

    @Transactional(readOnly = true)
    public QuestionResponse getQuestion(Long id) {
        Question question = findQuestion(id);
        return new QuestionResponse(question);
    }

    @Transactional
    public QuestionResponse update(Long id, QuestionUpdateRequest request) {
        Question question = findQuestion(id);
        question.update(request.getTitle(), request.getContent());
        return new QuestionResponse(question);
    }

    @Transactional
    public void delete(Long id) {
        Question question = findQuestion(id);
        questionRepository.delete(question);
    }

    private Question findQuestion(Long id) {
        return questionRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("질문을 찾을 수 없습니다: " + id));
    }
}
