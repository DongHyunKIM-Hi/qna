package com.example.qna.lab;

// synchronized 를 붙인 메서드에는 한 번에 한 스레드만 들어옵니다.
public class SyncCounter {

    private int count = 0;

    public synchronized void increase() {
        count++;
    }

    public synchronized int get() {
        return count;
    }
}
