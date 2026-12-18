package com.example.qna.lab;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

// 스레드 3개짜리 풀에 메일 7통을 맡깁니다.
public class PoolMailLab {

    public static void main(String[] args) throws InterruptedException {
        FakeMailSender mailSender = new FakeMailSender();
        ExecutorService pool = Executors.newFixedThreadPool(3);

        for (int i = 1; i <= 7; i++) {
            String to = "user" + i + "@example.com";
            pool.submit(() -> mailSender.send(to));
        }
        Lab.log("메일 7통을 풀에 맡겼습니다");

        // 새 일은 더 받지 않고, 맡은 일을 다 끝내면 스레드를 정리합니다.
        pool.shutdown();
        pool.awaitTermination(1, TimeUnit.MINUTES);
        Lab.log("main 이 할 일을 마쳤습니다");
    }
}
