# qna

Q&A 서비스입니다. 질문을 올리고, 답변을 받고, 도움이 된 답변을 채택합니다.

수업에서 빈 프로젝트부터 한 단계씩 만들어 가는 실습 저장소입니다.
**실습 단계 하나가 커밋 하나이고 태그 하나입니다.**

## 환경

| 항목 | 값 |
|---|---|
| Spring Boot | 4.1.3 |
| Java | 17 |
| 빌드 | Gradle (wrapper 포함) |
| 데이터베이스 | PostgreSQL |

데이터베이스는 `qna`를 미리 만들어 둡니다.

```sql
CREATE DATABASE qna;
```

접속 정보는 `src/main/resources/application.yml`에 있습니다. 비밀번호가 다르면 그 줄을 고칩니다.

```
jdbc:postgresql://localhost:5432/qna  ·  postgres / postgres
```

## 실행

```
./gradlew bootRun
```

`ddl-auto: create`라서 켤 때마다 테이블이 새로 만들어지고 실습용 데이터가 다시 들어갑니다.

요청 예시는 `requests.http`에 있습니다. 마지막 단계 기준이고, IntelliJ에서 위에서부터 차례로 보냅니다. 로그인 응답으로 받은 출입증(액세스 토큰)과 재발급권(리프레시 토큰)을 파일 맨 위의 안내대로 붙여 넣습니다. 같은 요청을 Postman으로 보내도 됩니다.

출입증에 도장을 찍는 비밀키는 `application.yml`의 기본값을 씁니다. 실제로 배포할 때는 환경 변수 `JWT_SECRET`으로 넣습니다.

## 단계별 태그

| 태그 | 완성된 상태 |
|---|---|
| `L1-01-crud` | 질문 등록·조회·수정·삭제. 공통 응답 형식과 예외 처리기 |
| `L1-02-self-report` | `X-Member-Id` 헤더로 요청자가 자기 번호를 밝힘. 작성자 규칙, 비밀 질문, 관리자 회원 목록 |
| `L1-03-cookie` | 쿠키 속성을 실험하는 `/lab/cookies` API |
| `L2-01-session` | 최근 본 질문을 세션에 담는 기능과 세션 실험 API |
| `L2-02-filter` | 요청 로그 필터와 헤더 검사 필터 (평범한 `Filter`) |
| `L2-03-once-per-request` | 두 필터를 `OncePerRequestFilter`로 교체 |
| `L2-04-interceptor` | `@AdminOnly`와 관리자 검사 인터셉터 |
| `L3-01-signup` | 회원에 비밀번호 추가, 가입 API |
| `L3-02-login` | 로그인·로그아웃. 세션에 로그인한 회원 번호를 담음 |
| `L3-03-session-auth` | 신원을 헤더가 아니라 세션에서. `X-Member-Id` 제거 |
| `L4-01-security-on` | 스프링 시큐리티 의존성 추가. 설정 없음 — 전 경로 401 |
| `L4-02-security-config` | 최소 설정으로 기존 동작 복구 |
| `L4-03-bcrypt` | 비밀번호를 BCrypt로. 처음 데이터도 바꿔서 넣기 |
| `L4-04-authentication` | 로그인을 `AuthenticationManager`에게. 손으로 만든 필터 제거 |
| `L4-05-authorize` | 경로별 인가와 401·403 응답. 인터셉터 제거 |
| `L5-01-csrf-on` | `csrf.disable()` 제거로 CSRF 보호를 켬 — 토큰 없는 쓰기·로그인이 403. CSRF로 막힌 403은 본문 코드 `INVALID_CSRF_TOKEN` |
| `L5-02-csrf-token` | `csrf.spa()`로 토큰을 쿠키로 내려 주고받음. 로그인·가입만 예외 |
| `L5-03-cors` | `CorsConfigurationSource`로 허용 출처를 정함. preflight 200/403 |
| `L5-04-session-fixation` | 로그인 때 `changeSessionId`로 세션 번호표를 새로 발급 |
| `L5-05-concurrent-session` | 한 계정 한 자리. `equals`/`hashCode`와 동시 세션 제어 |
| `L6-01-jwt-provider` | jjwt로 출입증(JWT)을 만들고 확인하는 `JwtProvider`. 비밀키·수명 설정과 테스트 |
| `L6-02-token-login` | 로그인하면 세션 대신 출입증을 돌려줌 |
| `L6-03-jwt-filter` | `Authorization: Bearer`의 출입증을 확인해 신원을 올리는 `JwtAuthenticationFilter` |
| `L6-04-stateless` | `SessionCreationPolicy.STATELESS`. CSRF 보호와 동시 세션 제어 제거 |
| `L6-05-refresh-token` | 재발급권을 DB에 해시로 저장하고 `/api/auth/refresh`로 새 출입증 발급 |
| `L6-06-rotation` | 재발급권 회전, 재사용되면 그 회원의 재발급권 전부 폐기, 로그아웃은 재발급권 폐기 |

## 놓친 단계에서 합류하기

```
git clone https://github.com/DongHyunKIM-Hi/qna.git qna-class
cd qna-class
git fetch --tags --force
git switch -c my-L1-02 L1-02-self-report
```

마지막 줄의 태그를 합류하고 싶은 단계의 태그로 바꿉니다. 브랜치 이름에 태그 번호를 붙이면 중간에 다시 합류해도 이름이 겹치지 않습니다. `--force`는 전에 받아 둔 같은 이름의 태그가 있으면 수업 저장소의 태그로 바꿔 줍니다.

## 실습 계정

`L1-02-self-report`부터 들어 있는 데이터입니다. `L3-03-session-auth` 전까지는 헤더 `X-Member-Id`에 번호를 적고, 그 뒤로는 이메일과 비밀번호로 로그인합니다. `L6-02-token-login`부터는 로그인 응답의 출입증을 `Authorization` 헤더에 실어 보냅니다. 비밀번호는 `L3-01-signup`부터 들어 있습니다.

| 번호 | 이메일 | 비밀번호 | 닉네임 | 역할 | 쓴 글 |
|---|---|---|---|---|---|
| 1 | `member1@example.com` | `admin1234` | 관리자 | ADMIN | – |
| 2 | `member2@example.com` | `pass1234` | 열공회원 | USER | 질문 1(공개), 질문 2(비밀) |
| 3 | `member3@example.com` | `pass1234` | 새싹회원 | USER | 질문 3(공개) |

## 권한 규칙

로그인 방식이 바뀌어도 그대로 유지되는 요구사항입니다.

| 기능 | 비로그인 | 로그인 | 작성자 본인 | 관리자 |
|---|---|---|---|---|
| 질문·답변 조회 | O | O | O | O |
| 비밀 질문 상세 조회 | X | X | O | O |
| 질문·답변 작성 | X | O | – | O |
| 수정 | X | X | O | X |
| 삭제 | X | X | O | O |
| 답변 채택 | X | X | 질문 작성자만 | X |
| 회원 목록 | X | X | – | O |
