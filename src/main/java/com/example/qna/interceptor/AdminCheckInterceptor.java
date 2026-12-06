package com.example.qna.interceptor;

import com.example.qna.exception.ForbiddenException;
import com.example.qna.exception.UnauthenticatedException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

// @AdminOnly가 붙은 핸들러만 골라 관리자인지 검사하는 인터셉터입니다.
// 인터셉터는 안내데스크 뒤에 있어 어느 담당자에게 갈 요청인지 알고 있습니다.
// 로그인하지 않았으면 401, 로그인했지만 관리자가 아니면 403입니다.
@Slf4j
@Component
public class AdminCheckInterceptor implements HandlerInterceptor {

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

        // 세션을 직접 뒤지지 않고 시큐리티가 꺼내 둔 것을 봅니다.
        // 역할도 이미 거기에 들어 있어서 데이터베이스를 다시 보지 않습니다.
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {
            throw new UnauthenticatedException("로그인이 필요합니다");
        }
        boolean admin = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch("ROLE_ADMIN"::equals);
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
