package com.example.qna.lab;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// 질문 상세 화면에 필요한 세 가지를 세 곳에 동시에 묻고, 셋이 다 오면 합칩니다.
public class CombineLab {

    public static void main(String[] args) {
        ExecutorService pool = Executors.newFixedThreadPool(3);

        CompletableFuture<String> question = CompletableFuture.supplyAsync(() -> FakeApi.call("질문 본문", 1000), pool);
        CompletableFuture<String> author = CompletableFuture.supplyAsync(() -> FakeApi.call("작성자 정보", 1000), pool);
        CompletableFuture<String> views = CompletableFuture.supplyAsync(() -> FakeApi.call("조회수", 1000), pool);

        CompletableFuture<String> page = question
                .thenCombine(author, (q, a) -> q + " + " + a)
                .thenCombine(views, (qa, v) -> qa + " + " + v);

        Lab.log("화면: " + page.join());
        pool.shutdown();
    }
}
