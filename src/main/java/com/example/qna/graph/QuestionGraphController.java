package com.example.qna.graph;

import com.example.qna.dto.AnswerCreateRequest;
import com.example.qna.dto.AnswerResponse;
import com.example.qna.dto.QuestionResponse;
import com.example.qna.dto.QuestionSummaryResponse;
import com.example.qna.exception.UnauthenticatedException;
import com.example.qna.security.MemberUserDetails;
import com.example.qna.service.AnswerService;
import com.example.qna.service.QuestionService;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.BatchMapping;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;

// GraphQL 로 들어온 요청을 받습니다. 따로 읽어 와야 하는 필드마다 메서드를 하나씩 둡니다. 일은 REST 와 같은 서비스가 합니다.
@Controller
@RequiredArgsConstructor
public class QuestionGraphController {

    private final QuestionService questionService;
    private final AnswerService answerService;

    // Query 의 questions 필드
    @QueryMapping
    public List<QuestionSummaryResponse> questions() {
        return questionService.getQuestions();
    }

    // Query 의 question(id) 필드
    @QueryMapping
    public QuestionResponse question(@Argument Long id, @AuthenticationPrincipal MemberUserDetails member) {
        return questionService.getQuestion(id, member == null ? null : member.getMemberId());
    }

    // Question 의 answers 필드. 손님이 answers 를 적었을 때만 부릅니다.
    @SchemaMapping(typeName = "Question")
    public List<AnswerResponse> answers(QuestionResponse question) {
        return answerService.getAnswersAfter(question.getId(), 0L);
    }

    // QuestionSummary 의 answers 필드. 질문마다 따로 부르지 않고, 목록의 질문을 모두 모아 한 번만 부릅니다.
    @BatchMapping(typeName = "QuestionSummary", field = "answers")
    public Map<QuestionSummaryResponse, List<AnswerResponse>> answersOfAll(List<QuestionSummaryResponse> questions) {
        // 비밀 질문은 목록에서 제목도 가립니다. 답변도 읽지 않고 비워 둡니다.
        List<Long> ids = questions.stream()
                .filter(question -> !question.isSecret())
                .map(QuestionSummaryResponse::getId)
                .toList();
        Map<Long, List<AnswerResponse>> answers = answerService.getAnswersByQuestion(ids);
        return questions.stream().collect(Collectors.toMap(
                Function.identity(), question -> answers.getOrDefault(question.getId(), List.of())));
    }

    // Mutation 의 addAnswer 필드. REST 컨트롤러의 @Valid 는 여기서 돌지 않으므로 검사를 다시 적습니다.
    @MutationMapping
    public AnswerResponse addAnswer(@Argument Long questionId,
            @Argument @NotBlank(message = "내용은 비울 수 없습니다") String content,
            @AuthenticationPrincipal MemberUserDetails member) {
        if (member == null) {
            throw new UnauthenticatedException("로그인이 필요합니다");
        }
        return answerService.create(questionId, member.getMemberId(), new AnswerCreateRequest(content));
    }
}
