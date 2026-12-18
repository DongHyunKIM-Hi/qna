package com.example.qna.lab;

/**
 * 메일을 보내는 척만 합니다. 메일 서버가 느려서 한 통에 1초가 걸린다고 칩니다.
 */
public class FakeMailSender {

    public void send(String to) {
        Lab.log("메일 보내기 시작: " + to);
        Lab.sleep(1000);
        Lab.log("메일 보내기 끝: " + to);
    }
}
