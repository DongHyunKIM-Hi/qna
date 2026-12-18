package com.example.qna.lab;

// 스레드 두 개가 카운터 하나를 같이 씁니다. 각자 10,000번씩 올리므로 20000이 나와야 합니다.
public class RaceLab {

    public static void main(String[] args) throws InterruptedException {
        UnsafeCounter unsafe = new UnsafeCounter();
        runTwoThreads(() -> unsafe.increase());
        Lab.log("int 필드: " + unsafe.get());

        SyncCounter sync = new SyncCounter();
        runTwoThreads(() -> sync.increase());
        Lab.log("synchronized: " + sync.get());

        AtomicCounter atomic = new AtomicCounter();
        runTwoThreads(() -> atomic.increase());
        Lab.log("AtomicInteger: " + atomic.get());
    }

    // 같은 일(increase)을 스레드 두 개가 동시에 10,000번씩 합니다.
    private static void runTwoThreads(Runnable increase) throws InterruptedException {
        Runnable job = () -> {
            for (int i = 0; i < 10_000; i++) {
                increase.run();
            }
        };
        Thread t1 = new Thread(job, "worker-1");
        Thread t2 = new Thread(job, "worker-2");
        t1.start();
        t2.start();
        t1.join();
        t2.join();
    }
}
