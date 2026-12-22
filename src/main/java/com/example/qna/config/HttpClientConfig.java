package com.example.qna.config;

import com.example.qna.summary.SummaryApi;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.service.registry.ImportHttpServices;

// SummaryApi 의 구현을 만들어 빈으로 등록합니다. 서버 주소는 application.yml 의 summary 묶음에서 읽습니다.
@Configuration
@ImportHttpServices(group = "summary", types = SummaryApi.class)
public class HttpClientConfig {
}
