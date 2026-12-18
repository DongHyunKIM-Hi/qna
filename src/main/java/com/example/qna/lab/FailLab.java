package com.example.qna.lab;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// 세 곳 중 한 곳(작성자 정보)이 오류를 내는 경우입니다.
public class FailLab {

    public static void main(String[] args) {
        ExecutorService pool = Executors.newFixedThreadPool(3);

        CompletableFuture<String> question = CompletableFuture.supplyAsync(() -> FakeApi.call("질문 본문", 1000), pool);
        // 실패하면 대신 쓸 값을 정해 둡니다.
        CompletableFuture<String> author = CompletableFuture
                .supplyAsync(() -> FakeApi.fail("작성자 정보", 500), pool)
                .exceptionally(e -> "작성자 정보 없음");
        CompletableFuture<String> views = CompletableFuture.supplyAsync(() -> FakeApi.call("조회수", 1000), pool);

        CompletableFuture<String> page = question
                .thenCombine(author, (q, a) -> q + " + " + a)
                .thenCombine(views, (qa, v) -> qa + " + " + v);

        Lab.log("화면: " + page.join());
        pool.shutdown();
    }
}
