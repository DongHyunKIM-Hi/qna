package com.example.qna.lab;

// 다른 서버에 묻는 척만 합니다. 정한 시간이 지난 뒤 답을 돌려줍니다.
public final class FakeApi {

    private FakeApi() {
    }

    public static String call(String what, long millis) {
        Lab.log(what + " 요청");
        Lab.sleep(millis);
        Lab.log(what + " 응답");
        return what;
    }

    // 정한 시간이 지난 뒤 실패합니다(다른 서버가 오류를 낸 경우).
    public static String fail(String what, long millis) {
        Lab.log(what + " 요청");
        Lab.sleep(millis);
        throw new IllegalStateException(what + " 서버 오류");
    }
}
