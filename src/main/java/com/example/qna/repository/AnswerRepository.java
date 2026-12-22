package com.example.qna.repository;

import com.example.qna.domain.Answer;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AnswerRepository extends JpaRepository<Answer, Long> {

    // 한 질문의 답변을 달린 순서대로 읽습니다. 작성자도 한 번에 함께 읽어 옵니다.
    @EntityGraph(attributePaths = "author")
    List<Answer> findAllByQuestionIdOrderById(Long questionId);

    // 그중에서 번호가 id 보다 큰 답변만 읽습니다. 마지막으로 받은 답변 뒤에 달린 것입니다.
    @EntityGraph(attributePaths = "author")
    List<Answer> findAllByQuestionIdAndIdGreaterThanOrderById(Long questionId, Long id);

    // 여러 질문의 답변을 SQL 한 번으로 읽습니다.
    @EntityGraph(attributePaths = "author")
    List<Answer> findAllByQuestionIdInOrderById(Collection<Long> questionIds);
}
