package com.example.qna.config;

import java.util.Map;
import org.slf4j.MDC;
import org.springframework.core.task.TaskDecorator;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

// 일을 맡기는 스레드(요청 스레드)의 요청 번호(MDC)와 신원(SecurityContext)을
// 일을 맡은 스레드(메일 스레드)로 옮겨 주는 장식기입니다.
public class ContextCopyingTaskDecorator implements TaskDecorator {

    @Override
    public Runnable decorate(Runnable task) {
        // 여기는 일을 맡기는 스레드에서 실행됩니다. 이 스레드의 값을 꺼내 둡니다.
        Map<String, String> mdc = MDC.getCopyOfContextMap();
        SecurityContext securityContext = SecurityContextHolder.getContext();

        return () -> {
            // 여기부터는 일을 맡은 스레드에서 실행됩니다. 원래 값을 비켜 두고, 꺼내 둔 값을 넣습니다.
            Map<String, String> previousMdc = MDC.getCopyOfContextMap();
            SecurityContext previousSecurityContext = SecurityContextHolder.getContext();
            setMdc(mdc);
            SecurityContextHolder.setContext(securityContext);
            try {
                task.run();
            } finally {
                // 스레드는 다음 일에 다시 쓰이므로, 일이 끝나면 원래 값으로 돌려놓습니다.
                setMdc(previousMdc);
                SecurityContextHolder.setContext(previousSecurityContext);
            }
        };
    }

    private void setMdc(Map<String, String> values) {
        if (values == null) {
            MDC.clear();
        } else {
            MDC.setContextMap(values);
        }
    }
}
