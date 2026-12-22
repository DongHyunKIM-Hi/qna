package com.example.qna.repository;

import com.example.qna.domain.Answer;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AnswerRepository extends JpaRepository<Answer, Long> {

    // 한 질문의 답변을 달린 순서대로 읽습니다. 작성자도 한 번에 함께 읽어 옵니다.
    @EntityGraph(attributePaths = "author")
    List<Answer> findAllByQuestionIdOrderById(Long questionId);
}
