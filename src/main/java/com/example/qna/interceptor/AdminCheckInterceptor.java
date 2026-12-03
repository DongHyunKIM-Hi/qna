package com.example.qna.interceptor;

import com.example.qna.domain.Member;
import com.example.qna.exception.ForbiddenException;
import com.example.qna.repository.MemberRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

// @AdminOnly가 붙은 핸들러만 골라 관리자인지 검사하는 인터셉터입니다.
// 인터셉터는 안내데스크 뒤에 있어 어느 담당자에게 갈 요청인지 알고 있습니다.
@Slf4j
@Component
@RequiredArgsConstructor
public class AdminCheckInterceptor implements HandlerInterceptor {

    private final MemberRepository memberRepository;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        log.info("[AdminCheckInterceptor] preHandle {} {}", request.getMethod(), request.getRequestURI());

        // 정적 리소스 등은 HandlerMethod가 아니므로 바로 캐스팅하면 안 됩니다.
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }

        // @AdminOnly는 메서드에서 먼저 찾고, 없으면 클래스에서 찾습니다.
        AdminOnly adminOnly = handlerMethod.getMethodAnnotation(AdminOnly.class);
        if (adminOnly == null) {
            adminOnly = handlerMethod.getBeanType().getAnnotation(AdminOnly.class);
        }
        if (adminOnly == null) {
            return true;
        }

        // 여기서도 X-Member-Id 자기 신고를 믿습니다. 위조 헤더는 여전히 막지 못합니다.
        String headerValue = request.getHeader("X-Member-Id");
        if (headerValue == null) {
            throw new ForbiddenException("관리자만 접근할 수 있습니다");
        }
        boolean admin = memberRepository.findById(Long.parseLong(headerValue))
                .map(Member::isAdmin)
                .orElse(false);
        if (!admin) {
            // 인터셉터에서 던진 예외는 필터와 달리 @RestControllerAdvice가 잡아 줍니다.
            throw new ForbiddenException("관리자만 접근할 수 있습니다");
        }
        return true;
    }

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler,
            @Nullable ModelAndView modelAndView) {
        log.info("[AdminCheckInterceptor] postHandle {} {}", request.getMethod(), request.getRequestURI());
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler,
            @Nullable Exception ex) {
        log.info("[AdminCheckInterceptor] afterCompletion {} {} 상태 {} 예외 {}",
                request.getMethod(), request.getRequestURI(), response.getStatus(),
                ex == null ? "없음" : ex.getClass().getSimpleName());
    }
}
