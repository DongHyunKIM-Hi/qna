package com.example.qna.lab;

// 보낸 메일 수를 셉니다. 아무 장치 없이 int 필드를 1씩 올립니다.
public class UnsafeCounter {

    private int count = 0;

    public void increase() {
        count++;
    }

    public int get() {
        return count;
    }
}
