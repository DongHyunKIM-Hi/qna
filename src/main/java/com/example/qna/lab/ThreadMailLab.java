package com.example.qna.lab;

// 메일 세 통을 스레드 세 개에 나눠 맡깁니다.
public class ThreadMailLab {

    public static void main(String[] args) throws InterruptedException {
        FakeMailSender mailSender = new FakeMailSender();

        // 스레드가 할 일(Runnable)을 람다로 적고, 알아보기 쉽게 이름을 붙입니다.
        Thread t1 = new Thread(() -> mailSender.send("a@example.com"), "mail-1");
        Thread t2 = new Thread(() -> mailSender.send("b@example.com"), "mail-2");
        Thread t3 = new Thread(() -> mailSender.send("c@example.com"), "mail-3");

        // start() 를 불러야 새 스레드가 일을 시작합니다.
        t1.start();
        t2.start();
        t3.start();
        Lab.log("세 스레드에 맡겼습니다");

        // join() 은 그 스레드가 끝날 때까지 main 을 기다리게 합니다.
        t1.join();
        t2.join();
        t3.join();
        Lab.log("main 이 할 일을 마쳤습니다");
    }
}
