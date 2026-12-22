package com.example.qna.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// 여러 대 가운데 어느 서버가 답했는지 알려 주는 실습용 API 입니다.
@RestController
@RequestMapping("/lab/server")
public class LabServerController {

    // 새 버전을 내보낼 때 이 글자를 바꿉니다. 손님이 받은 답만 보고 어느 버전인지 알 수 있습니다.
    private static final String VERSION = "v1";

    private final String name;

    // 이름이 없으면(IntelliJ 에서 켜면) local 이라고 답합니다.
    public LabServerController(@Value("${app.name:local}") String name) {
        this.name = name;
    }

    @GetMapping
    public String whoAmI() {
        return name + " " + VERSION + "\n";
    }

    // 정한 초만큼 붙잡고 있다가 답합니다. 오래 걸리는 요청을 흉내 냅니다.
    @GetMapping("/slow/{seconds}")
    public String slow(@PathVariable int seconds) throws InterruptedException {
        Thread.sleep(seconds * 1000L);
        return name + " " + VERSION + "\n";
    }
}
