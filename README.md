# Chapter Quiz Service

단원별 문제 풀이, 문제 제출, 풀이 이력 조회를 제공하는 서비스입니다. 도메인별 멀티 모듈 구조, 각 모듈 내부 계층 분리, 테스트, Swagger, Docker Compose를 포함했습니다.

## 기술 스택

- Java 21
- Spring Boot 4, Spring MVC, Spring Data JPA
- Flyway
- MySQL 8.4
- H2, JUnit 5, MockMvc
- springdoc-openapi

## 모듈 구조

- `app`: Spring Boot 진입점, Controller, Request/Response DTO, 예외 처리, Swagger, 모듈 조립
- `common`: 공통 예외, 공통 에러 코드
- `domain/problem`: chapter 존재 확인, 문제 조회, 미풀이 랜덤 문제 추출, 최근 제시 문제 상태 검증/저장
- `domain/submission`: 답안 제출, 중복 제출 차단, 채점, 제출 이력 상세 조회
- `domain/statistics`: 정답률 누적, 30명 기준/반올림 규칙, 정답률 조회

## 모듈 의존

- `app -> domain/problem, domain/submission, domain/statistics, common`
- `domain/submission -> domain/problem, domain/statistics, common`
- `domain/problem -> common`
- `domain/statistics -> common`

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

스키마와 초기 데이터는 Flyway migration으로 관리합니다.
애플리케이션 시작 시 `app/src/main/resources/db/migration` 아래 SQL이 순서대로 적용되며, JPA는 `ddl-auto=validate`로 매핑만 검증합니다.

### Docker Compose

```bash
docker compose up --build
```

애플리케이션은 `http://localhost:8080`에서 실행됩니다.

## API 요약

- `POST /api/v1/chapters/{chapterId}/problems/random`
  - 요청: `userId`, 선택값 `skipProblemId`
  - 미풀이 문제 1개를 랜덤 반환합니다. `skipProblemId`를 보내면 현재 사용자가 방금 보고 있던 같은 chapter의 문제를 건너뛰는 의미로 해석하며, 서버는 직전에 제시한 문제와 일치할 때만 다음 추출 후보에서 제외합니다.
- `POST /api/v1/problems/{problemId}/submissions`
  - 객관식/주관식 제출을 처리하고 즉시 정답 상태와 해설을 반환합니다.
- `GET /api/v1/users/{userId}/problems/{problemId}/submission`
  - 사용자의 풀이 이력을 상세 조회합니다.

Swagger UI: `http://localhost:8080/swagger-ui.html`

## 설계 포인트

- 랜덤 문제 조회는 `domain/problem` 모듈의 `GetRandomProblemUseCase`가 담당하고, 사용자의 기풀이 문제 판별은 `domain/problem`이 정의한 포트를 `domain/submission`이 구현하는 방식으로 연결했습니다. 따라서 문제 모듈은 `quiz_submissions` 테이블 구현에 직접 의존하지 않습니다.
- 랜덤 문제 후보는 전체 ID를 애플리케이션 메모리로 가져오지 않고, 미풀이 개수 조회 후 랜덤 offset에 해당하는 1건만 DB에서 읽어오도록 구성해 chapter 내 문제 수가 많아져도 조회 비용이 불필요하게 커지지 않도록 했습니다.
- 제출/채점은 `domain/submission` 모듈의 `SubmitProblemAnswerUseCase`, 이력 상세 조회는 `domain/submission` 모듈의 `GetSubmissionDetailUseCase`로 분리했습니다.
- 정답률은 제출 시 `problem_statistics` 테이블에 누적해 조회 비용을 줄였습니다.
- DB 스키마와 샘플 데이터는 Flyway versioned migration으로 관리해 MySQL/H2 테스트 환경 모두에서 같은 초기 상태를 재현합니다.
- 부분 정답은 객관식에서 “정답을 1개 이상 포함했지만 완전 일치하지 않은 경우”로 판정합니다.
- 동일 사용자/문제 중복 제출은 유니크 제약과 애플리케이션 검사로 차단합니다.
- 객관식 제출은 5지선다 규칙에 맞게 `1..5` 범위의 선택지만 허용합니다.
- 정답률은 30명 이상 풀이 시에만 반올림된 정수 퍼센트로 반환하고, 미만이면 `null`입니다.

## 테스트

```bash
./gradlew test
```

### 단위 테스트

- `domain/problem`
  - chapter 존재 확인과 문제 조회/매핑
  - 최근 제시 문제 상태 저장 및 조회
  - 랜덤 조회 대상 문제 후보 구성
- `domain/submission`
  - `AnswerEvaluator`의 정답/부분 정답/오답 판정
  - 제출 저장 시 중복 제출 예외 변환
  - 제출 이력 조회 매핑
- `domain/statistics`
  - 정답률 반올림 계산
  - 30명 미만 풀이 시 `null` 반환
  - 부분 정답을 오답으로 집계

### 통합 테스트

- 같은 chapter에서 미풀이 문제 1건 랜덤 조회
- `skipProblemId`는 바로 직전에 제시된 문제에만 유효
- 모든 문제를 푼 경우 `NO_AVAILABLE_PROBLEM` 반환
- 중복 제출 시 `DUPLICATE_SUBMISSION` 반환
- 객관식 부분 정답 판정
- 정답률 30명 기준 및 반올림 규칙
- 풀이 이력 상세 조회
