package com.example.qna.lab;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

// 결과가 있는 일(Callable)을 풀에 맡기고, Future 로 결과를 받습니다.
public class FutureLab {

    public static void main(String[] args) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(2);

        Future<String> author = pool.submit(() -> FakeApi.call("작성자 정보", 1000));
        Lab.log("맡기고 바로 다음 줄로 왔습니다");

        // get() 은 결과가 나올 때까지 main 을 멈춰 세웁니다.
        String result = author.get();
        Lab.log("받은 결과: " + result);

        pool.shutdown();
    }
}
