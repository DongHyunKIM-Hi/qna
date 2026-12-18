package com.example.qna.lab;

import java.util.concurrent.atomic.AtomicInteger;

// AtomicInteger 는 "읽고, 1 더하고, 쓰기"를 다른 스레드가 끼어들 수 없는 한 동작으로 합니다.
public class AtomicCounter {

    private final AtomicInteger count = new AtomicInteger();

    public void increase() {
        count.incrementAndGet();
    }

    public int get() {
        return count.get();
    }
}
