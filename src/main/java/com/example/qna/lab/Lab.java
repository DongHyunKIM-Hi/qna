package com.example.qna.lab;

/**
 * 실습에서 함께 쓰는 도구입니다.
 * log 는 첫 로그를 찍은 순간부터 몇 ms 지났는지와, 지금 이 줄을 실행하는 스레드의 이름을 함께 찍습니다.
 */
public final class Lab {

    private static final long START = System.currentTimeMillis();

    private Lab() {
    }

    public static void log(String message) {
        long elapsed = System.currentTimeMillis() - START;
        System.out.printf("%5dms [%s] %s%n", elapsed, Thread.currentThread().getName(), message);
    }

    // 일부러 기다립니다. 느린 메일 서버나 느린 외부 서버를 흉내 냅니다.
    public static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
    }
}
