package com.example.qna.lab;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

// 세 곳 중 한 곳(조회수)이 3초나 걸리는 경우입니다.
public class SlowLab {

    public static void main(String[] args) {
        ExecutorService pool = Executors.newFixedThreadPool(3);

        CompletableFuture<String> question = CompletableFuture.supplyAsync(() -> FakeApi.call("질문 본문", 1000), pool);
        CompletableFuture<String> author = CompletableFuture.supplyAsync(() -> FakeApi.call("작성자 정보", 1000), pool);
        // 1.5초 안에 오지 않으면 대신 쓸 값을 정해 둡니다.
        CompletableFuture<String> views = CompletableFuture
                .supplyAsync(() -> FakeApi.call("조회수", 3000), pool)
                .completeOnTimeout("조회수 -", 1500, TimeUnit.MILLISECONDS);

        CompletableFuture<String> page = question
                .thenCombine(author, (q, a) -> q + " + " + a)
                .thenCombine(views, (qa, v) -> qa + " + " + v);

        Lab.log("화면: " + page.join());
        pool.shutdown();
    }
}
