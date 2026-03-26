# Chapter Quiz Service

단원별 문제 풀이, 문제 제출, 풀이 이력 조회를 제공하는 과제용 Spring Boot 서비스입니다. 요구사항 기능과 우대사항을 함께 반영하기 위해 멀티 모듈 구조, DDD 스타일 계층 분리, 테스트, Swagger, Docker Compose를 포함했습니다.

## 기술 스택

- Java 21
- Spring Boot 4, Spring MVC, Spring Data JPA
- MySQL 8.4
- H2, JUnit 5, MockMvc
- springdoc-openapi

## 모듈 구조

- `app`: Spring Boot 진입점, REST API, 예외 처리, Swagger, 실행 설정
- `application`: 유스케이스와 트랜잭션 경계
- `domain`: 문제/채점/제출 도메인 모델과 포트
- `infrastructure`: JPA 엔티티, 리포지토리, 포트 어댑터
- `common`: 공통 예외

## 실행 방법

### 로컬 실행

```bash
./gradlew test
./gradlew :app:bootRun
```

기본 DB 연결 정보는 아래와 같습니다.

- URL: `jdbc:mysql://localhost:3306/chapter_quiz`
- USERNAME: `chapterquiz`
- PASSWORD: `chapterquiz`

### Docker Compose

```bash
docker compose up --build
```

애플리케이션은 `http://localhost:8080`에서 실행됩니다.

## API 요약

- `POST /api/v1/chapters/{chapterId}/problems/random`
  - 요청: `userId`, 선택값 `skipProblemId`
  - 미풀이 문제 1개를 랜덤 반환합니다. `skipProblemId`를 보내면 서버가 마지막으로 제공한 동일 chapter 문제와 일치하는 경우에만 바로 직전 문제로 인정해 제외합니다.
- `POST /api/v1/problems/{problemId}/submissions`
  - 객관식/주관식 제출을 처리하고 즉시 정답 상태와 해설을 반환합니다.
- `GET /api/v1/users/{userId}/problems/{problemId}/submission`
  - 사용자의 풀이 이력을 상세 조회합니다.

Swagger UI: `http://localhost:8080/swagger-ui.html`

## 설계 포인트

- 정답률은 제출 시 `problem_statistics` 테이블에 누적해 조회 비용을 줄였습니다.
- 부분 정답은 객관식에서 “정답을 1개 이상 포함했지만 완전 일치하지 않은 경우”로 판정합니다.
- 동일 사용자/문제 중복 제출은 유니크 제약과 애플리케이션 검사로 차단합니다.
- 객관식 제출은 5지선다 규칙에 맞게 `1..5` 범위의 선택지만 허용합니다.
- 정답률은 30명 이상 풀이 시에만 반올림된 정수 퍼센트로 반환하고, 미만이면 `null`입니다.

## 테스트

```bash
./gradlew test
```

- 단위 테스트: `AnswerEvaluatorTest`
- 단위 테스트: `QuizSubmissionPersistenceAdapterTest`
- 통합 테스트: `QuizControllerIntegrationTest`
