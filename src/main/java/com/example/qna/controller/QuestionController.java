package com.example.qna.controller;

import com.example.qna.annotation.LoginMemberId;
import com.example.qna.check.ContentChecker;
import com.example.qna.dto.ApiResponse;
import com.example.qna.dto.QuestionCreateRequest;
import com.example.qna.dto.QuestionResponse;
import com.example.qna.dto.QuestionSummaryResponse;
import com.example.qna.dto.QuestionUpdateRequest;
import com.example.qna.dto.SummaryResponse;
import com.example.qna.service.QuestionService;
import com.example.qna.service.SummaryService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

// 회원 번호는 시큐리티가 확인한 신원에서 옵니다. 본문이나 주소에 적어 보낼 자리가 없습니다.
// 컨트롤러는 세션도 헤더도 모르고, @LoginMemberId가 채워 준 번호만 받습니다.
@RestController
@RequestMapping("/api/questions")
@RequiredArgsConstructor
public class QuestionController {

    private final QuestionService questionService;
    private final ContentChecker contentChecker;
    private final SummaryService summaryService;

    // 세션 보관함에서 이 칸 이름으로 최근 본 질문 목록을 찾습니다.
    private static final String RECENT_KEY = "recentQuestionIds";
    private static final int RECENT_MAX = 5;

    @GetMapping
    public ApiResponse<List<QuestionSummaryResponse>> getQuestions() {
        return ApiResponse.ok(questionService.getQuestions());
    }

    @GetMapping("/recent")
    public ApiResponse<List<QuestionSummaryResponse>> getRecentQuestions(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return ApiResponse.ok(List.of());
        }
        List<Long> ids = readRecentIds(session);
        return ApiResponse.ok(questionService.getQuestionsByIds(ids));
    }

    @GetMapping("/{id}")
    public ApiResponse<QuestionResponse> getQuestion(
            @PathVariable Long id,
            @LoginMemberId Long memberId,
            HttpServletRequest request) {
        QuestionResponse response = questionService.getQuestion(id, memberId);
        rememberRecent(request, id);
        return ApiResponse.ok(response);
    }

    // 요약은 그 질문의 상세를 볼 수 있는 사람에게만 보여 줍니다. 권한 검사는 getQuestion 이 합니다.
    @GetMapping("/{id}/summary")
    public ApiResponse<SummaryResponse> getSummary(@PathVariable Long id, @LoginMemberId Long memberId) {
        QuestionResponse question = questionService.getQuestion(id, memberId);
        return ApiResponse.ok(summaryService.summarize(question));
    }

    // 상세를 열 때마다 세션 보관함에 번호를 쌓습니다.
    // getSession()은 세션이 없으면 새로 만듭니다. 여기서는 그것이 의도입니다.
    private void rememberRecent(HttpServletRequest request, Long id) {
        HttpSession session = request.getSession();
        List<Long> ids = new ArrayList<>(readRecentIds(session));
        ids.remove(id);
        ids.add(0, id);
        if (ids.size() > RECENT_MAX) {
            // subList 는 원래 목록을 들여다보는 창일 뿐이라 Redis 에 저장할 수 없습니다. 새 목록에 옮겨 담습니다.
            ids = new ArrayList<>(ids.subList(0, RECENT_MAX));
        }
        session.setAttribute(RECENT_KEY, ids);
    }

    @SuppressWarnings("unchecked")
    private List<Long> readRecentIds(HttpSession session) {
        Object value = session.getAttribute(RECENT_KEY);
        return value == null ? List.of() : (List<Long>) value;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<QuestionResponse> createQuestion(
            @LoginMemberId Long memberId,
            @Valid @RequestBody QuestionCreateRequest request) {
        // 저장하기 전에 바깥 검사 서버에 묻습니다. 통과하지 못하면 예외가 나서 저장하지 않습니다.
        contentChecker.check(request.getTitle() + "\n" + request.getContent());
        return ApiResponse.ok(questionService.create(memberId, request));
    }

    @PatchMapping("/{id}")
    public ApiResponse<QuestionResponse> updateQuestion(
            @PathVariable Long id,
            @LoginMemberId Long memberId,
            @RequestBody QuestionUpdateRequest request) {
        return ApiResponse.ok(questionService.update(id, memberId, request));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteQuestion(
            @PathVariable Long id,
            @LoginMemberId Long memberId) {
        questionService.delete(id, memberId);
    }
}
