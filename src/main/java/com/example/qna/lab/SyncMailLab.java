package com.example.qna.lab;

// 메일 세 통을 차례로 보냅니다. 한 통이 끝나야 다음 통을 보냅니다.
public class SyncMailLab {

    public static void main(String[] args) {
        FakeMailSender mailSender = new FakeMailSender();

        mailSender.send("a@example.com");
        mailSender.send("b@example.com");
        mailSender.send("c@example.com");

        Lab.log("main 이 할 일을 마쳤습니다");
    }
}
