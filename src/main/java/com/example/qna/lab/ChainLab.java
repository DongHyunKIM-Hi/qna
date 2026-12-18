package com.example.qna.lab;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// 결과가 오면 할 일을 미리 이어 붙여 둡니다. main 은 기다리지 않습니다.
public class ChainLab {

    public static void main(String[] args) {
        ExecutorService pool = Executors.newFixedThreadPool(2);

        CompletableFuture
                .supplyAsync(() -> FakeApi.call("작성자 정보", 1000), pool)
                .thenApply(author -> author + "(열공회원)")
                .thenAccept(text -> Lab.log("받아서 바꾼 결과: " + text));
        Lab.log("이어 붙여 두고 바로 다음 줄로 왔습니다");

        // 새 일은 더 받지 않습니다. 이미 맡긴 일과 이어 붙인 일은 끝까지 합니다.
        pool.shutdown();
    }
}
