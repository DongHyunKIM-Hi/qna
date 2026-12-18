package com.example.qna.service;

import com.example.qna.domain.Member;
import com.example.qna.domain.Question;
import com.example.qna.dto.QuestionCreateRequest;
import com.example.qna.dto.QuestionResponse;
import com.example.qna.dto.QuestionSummaryResponse;
import com.example.qna.dto.QuestionUpdateRequest;
import com.example.qna.exception.ForbiddenException;
import com.example.qna.exception.NotFoundException;
import com.example.qna.exception.UnauthenticatedException;
import com.example.qna.repository.MemberRepository;
import com.example.qna.repository.QuestionRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class QuestionService {

    private final QuestionRepository questionRepository;
    private final MemberRepository memberRepository;

    // 질문이 새로 생기면 목록이 바뀌므로, 기억해 둔 목록을 지웁니다.
    @Transactional
    @CacheEvict(value = "questions", allEntries = true)
    public QuestionResponse create(Long memberId, QuestionCreateRequest request) {
        Member author = findMember(memberId);
        Question question = new Question(
                request.getTitle(), request.getContent(), request.isSecret(), author);
        questionRepository.save(question);
        return new QuestionResponse(question);
    }

    // 목록을 "questions" 캐시에 기억해 둡니다. 두 번째부터는 메서드를 실행하지 않고 기억해 둔 목록을 돌려줍니다.
    @Transactional(readOnly = true)
    @Cacheable("questions")
    public List<QuestionSummaryResponse> getQuestions() {
        return questionRepository.findAllByOrderByIdDesc().stream()
                .map(QuestionSummaryResponse::new)
                .toList();
    }

    // 상세는 질문 번호를 키로 "question" 캐시에 기억해 둡니다.
    // 비밀 질문은 기억하지 않습니다. 캐시에서 꺼내 줄 때는 아래의 권한 검사를 건너뛰기 때문입니다.
    @Transactional(readOnly = true)
    @Cacheable(value = "question", key = "#id", unless = "#result.secret")
    public QuestionResponse getQuestion(Long id, Long memberId) {
        Question question = findQuestion(id);
        // 비밀 질문은 작성자와 관리자만 볼 수 있습니다.
        // 로그인하지 않았으면 401, 로그인했지만 남의 글이면 403입니다.
        if (question.isSecret()) {
            if (memberId == null) {
                throw new UnauthenticatedException("로그인이 필요합니다");
            }
            if (!canRead(question, memberId)) {
                throw new ForbiddenException("비밀 질문은 작성자와 관리자만 볼 수 있습니다");
            }
        }
        return new QuestionResponse(question);
    }

    // 고치면 목록과 그 질문의 상세가 모두 바뀌므로, 두 캐시에서 지웁니다.
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "questions", allEntries = true),
            @CacheEvict(value = "question", key = "#id")
    })
    public QuestionResponse update(Long id, Long memberId, QuestionUpdateRequest request) {
        Question question = findQuestion(id);
        Member member = findMember(memberId);
        // 수정은 작성자만 할 수 있습니다. 관리자도 남의 글을 고치지 못합니다.
        if (!question.isWrittenBy(member)) {
            throw new ForbiddenException("질문은 작성자만 수정할 수 있습니다");
        }
        question.update(request.getTitle(), request.getContent());
        return new QuestionResponse(question);
    }

    // 지울 때도 목록과 그 질문의 상세를 두 캐시에서 지웁니다.
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "questions", allEntries = true),
            @CacheEvict(value = "question", key = "#id")
    })
    public void delete(Long id, Long memberId) {
        Question question = findQuestion(id);
        Member member = findMember(memberId);
        // 삭제는 작성자와 관리자가 할 수 있습니다.
        if (!question.isWrittenBy(member) && !member.isAdmin()) {
            throw new ForbiddenException("질문은 작성자와 관리자만 삭제할 수 있습니다");
        }
        questionRepository.delete(question);
    }

    // 세션에 쌓인 번호로 질문을 찾습니다. 번호 순서를 그대로 지킵니다.
    @Transactional(readOnly = true)
    public List<QuestionSummaryResponse> getQuestionsByIds(List<Long> ids) {
        return ids.stream()
                .map(questionRepository::findById)
                .filter(java.util.Optional::isPresent)
                .map(java.util.Optional::get)
                .map(QuestionSummaryResponse::new)
                .toList();
    }

    private boolean canRead(Question question, Long memberId) {
        Member member = findMember(memberId);
        return question.isWrittenBy(member) || member.isAdmin();
    }

    private Question findQuestion(Long id) {
        return questionRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("질문을 찾을 수 없습니다: " + id));
    }

    private Member findMember(Long memberId) {
        return memberRepository.findById(memberId)
                .orElseThrow(() -> new NotFoundException("회원을 찾을 수 없습니다: " + memberId));
    }
}
