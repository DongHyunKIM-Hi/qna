package com.example.qna.lab;

import org.springframework.core.task.TaskRejectedException;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

// 스프링의 실행기(ThreadPoolTaskExecutor)에 메일 10통을 한꺼번에 맡깁니다.
// 스레드 2개 → 줄 2통 → 스레드 4개 순서로 차고, 그다음은 거절되는 것을 봅니다.
public class TaskExecutorLab {

    public static void main(String[] args) {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);   // 평소에 일하는 스레드 수
        executor.setQueueCapacity(2);  // 스레드가 모두 바쁠 때 일이 기다리는 줄의 길이
        executor.setMaxPoolSize(4);    // 줄까지 가득 차면 스레드를 몇 개까지 늘릴지
        executor.setThreadNamePrefix("mail-");
        // 닫을 때 맡은 일을 마저 끝내도록 최대 10초 기다립니다.
        // 이 두 줄이 없으면 shutdown() 이 하던 일을 멈추고 줄에 선 일을 버립니다.
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(10);
        executor.initialize();

        FakeMailSender mailSender = new FakeMailSender();
        for (int i = 1; i <= 10; i++) {
            String to = "user" + i + "@example.com";
            try {
                executor.execute(() -> mailSender.send(to));
                Lab.log(i + "번 맡김 → 스레드 " + executor.getPoolSize() + "개, 줄 " + executor.getQueueSize() + "통");
            } catch (TaskRejectedException e) {
                Lab.log(i + "번 거절됨");
            }
        }

        executor.shutdown();
        Lab.log("main 이 할 일을 마쳤습니다");
    }
}
