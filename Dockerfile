# 앱을 담을 이미지를 만드는 순서입니다. 먼저 ./gradlew bootJar 로 만든 jar 파일이 있어야 합니다.
# 자바 17을 실행만 할 수 있는 이미지에서 시작합니다.
FROM eclipse-temurin:17-jre
WORKDIR /app
# 컨테이너의 시계를 한국 시간에 맞춥니다. 적지 않으면 로그와 작성 시각이 9시간 이르게 찍힙니다.
ENV TZ=Asia/Seoul
COPY build/libs/qna-0.0.1-SNAPSHOT.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
