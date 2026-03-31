# 태스크: 뽀모도로 타이머 웹서비스

**Input**: 설계 문서 `/specs/001-pomodoro-timer/`
**Prerequisites**: plan.md (필수), spec.md (필수), data-model.md, contracts/api.md, research.md, quickstart.md

**Tests**: 헌법 원칙 I (테스트 우선 개발)에 따라 모든 기능에 테스트를 포함한다.

**Organization**: 사용자 스토리별로 그룹화하여 독립적 구현 및 테스트를 지원한다.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: 병렬 실행 가능 (서로 다른 파일, 의존성 없음)
- **[Story]**: 소속 사용자 스토리 (예: US1, US2, US3)
- 각 태스크에 정확한 파일 경로 포함

## 경로 규칙

- 소스: `src/main/kotlin/com/example/speckittest/`
- 리소스: `src/main/resources/`
- 테스트: `src/test/kotlin/com/example/speckittest/`

---

## Phase 1: 셋업 (프로젝트 초기화)

**목적**: 빌드 설정, 의존성 추가, 기본 인프라 구성

- [x] T001 build.gradle.kts에 Spring Data JPA, H2, Thymeleaf, Actuator 의존성 추가 (`build.gradle.kts`)
- [x] T002 application.properties에 H2, JPA, Thymeleaf, Actuator 설정 구성 (`src/main/resources/application.properties`)
- [x] T003 [P] 도메인 enum TimerMode (POMODORO, SHORT_BREAK, LONG_BREAK) 생성 (`src/main/kotlin/com/example/speckittest/domain/TimerMode.kt`)
- [x] T004 [P] 도메인 enum SessionStatus (IDLE, RUNNING, PAUSED) 생성 (`src/main/kotlin/com/example/speckittest/domain/SessionStatus.kt`)
- [x] T005 [P] 공통 에러 응답 DTO ErrorResponse (code, message, details) 생성 (`src/main/kotlin/com/example/speckittest/dto/ErrorResponse.kt`)
- [x] T006 DB 스키마 정의 — pomodoro_session, session_history, task, settings 테이블 (`src/main/resources/schema.sql`)
- [x] T007 초기 데이터 삽입 — 기본 Settings (25/5/15/4/false/false)와 초기 PomodoroSession 레코드 (`src/main/resources/data.sql`)

**체크포인트**: `./gradlew build` 성공, H2 테이블 자동 생성 확인

---

## Phase 2: 기반 구축 (모든 스토리의 전제조건)

**목적**: 모든 사용자 스토리가 의존하는 엔티티, 리포지토리, 공통 설정 구성

**⚠️ 중요**: 이 페이즈가 완료되어야 사용자 스토리 작업을 시작할 수 있다

- [x] T008 [P] Settings JPA 엔티티 생성 — 명시적 테이블/컬럼명, 유효성 검증 포함 (`src/main/kotlin/com/example/speckittest/domain/Settings.kt`)
- [x] T009 [P] PomodoroSession JPA 엔티티 생성 — 상태 전이 필드 포함 (`src/main/kotlin/com/example/speckittest/domain/PomodoroSession.kt`)
- [x] T010 [P] SessionHistory JPA 엔티티 생성 — 인덱스 선언 포함 (`src/main/kotlin/com/example/speckittest/domain/SessionHistory.kt`)
- [x] T011 [P] Task JPA 엔티티 생성 — display_order 인덱스 포함 (`src/main/kotlin/com/example/speckittest/domain/Task.kt`)
- [x] T012 [P] SettingsRepository 인터페이스 생성 (`src/main/kotlin/com/example/speckittest/repository/SettingsRepository.kt`)
- [x] T013 [P] PomodoroSessionRepository 인터페이스 생성 (`src/main/kotlin/com/example/speckittest/repository/PomodoroSessionRepository.kt`)
- [x] T014 [P] SessionHistoryRepository 인터페이스 생성 (`src/main/kotlin/com/example/speckittest/repository/SessionHistoryRepository.kt`)
- [x] T015 [P] TaskRepository 인터페이스 생성 — findAllByOrderByDisplayOrderAsc, deleteByCompletedTrue 쿼리 포함 (`src/main/kotlin/com/example/speckittest/repository/TaskRepository.kt`)
- [x] T016 DataInitializer 생성 — 애플리케이션 시작 시 기본 Settings/PomodoroSession 레코드 확인 및 생성 (`src/main/kotlin/com/example/speckittest/config/DataInitializer.kt`)
- [x] T017 글로벌 예외 핸들러 생성 — @RestControllerAdvice, ErrorResponse 반환 (`src/main/kotlin/com/example/speckittest/config/GlobalExceptionHandler.kt`)

**체크포인트**: `./gradlew bootRun` 성공, H2 콘솔에서 4개 테이블과 초기 데이터 확인

---

## Phase 3: 사용자 스토리 1 — 뽀모도로 타이머 실행 (Priority: P1) 🎯 MVP

**목표**: START/STOP 버튼으로 뽀모도로 타이머를 시작/일시정지하고, MM:SS 카운트다운과 원형 프로그래스 인디케이터를 표시한다.

**독립 테스트**: 기본 25분 뽀모도로 타이머를 시작/일시정지/재개할 수 있으며, 브라우저 탭 제목에 남은 시간이 연동된다.

### 테스트 (US1) — 테스트 먼저 작성, 실패 확인 후 구현 ⚠️

- [x] T018 [P] [US1] PomodoroSessionService 단위 테스트 작성 — 시작/일시정지/동기화 로직 (`src/test/kotlin/com/example/speckittest/service/PomodoroSessionServiceTest.kt`)
- [x] T019 [P] [US1] SessionApiController 통합 테스트 작성 — GET current, POST start/pause/sync 엔드포인트 (`src/test/kotlin/com/example/speckittest/controller/SessionApiControllerTest.kt`)

### 구현 (US1)

- [x] T020 [P] [US1] SessionResponse DTO 생성 — currentMode, remainingSeconds, status, 카운터, totalSeconds, 자동시작 플래그 (`src/main/kotlin/com/example/speckittest/dto/SessionResponse.kt`)
- [x] T021 [P] [US1] SyncRequest DTO 생성 — remainingSeconds 필드 (`src/main/kotlin/com/example/speckittest/dto/SyncRequest.kt`)
- [x] T022 [US1] SettingsService 생성 — 현재 설정 조회 로직 (`src/main/kotlin/com/example/speckittest/service/SettingsService.kt`)
- [x] T023 [US1] PomodoroSessionService 생성 — getCurrentSession, startSession, pauseSession, syncRemainingSeconds 로직 (`src/main/kotlin/com/example/speckittest/service/PomodoroSessionService.kt`)
- [x] T024 [US1] SessionApiController 생성 — GET /api/v1/sessions/current, POST start/pause/sync 엔드포인트 (`src/main/kotlin/com/example/speckittest/controller/SessionApiController.kt`)
- [x] T025 [US1] PageController 생성 — GET / 메인 페이지 렌더링, 세션/설정 데이터 모델 전달 (`src/main/kotlin/com/example/speckittest/controller/PageController.kt`)
- [x] T026 [US1] Thymeleaf index.html 생성 — 타이머 표시 영역 (MM:SS), SVG 원형 프로그래스바, START/STOP 버튼, 세션 카운터 (`src/main/resources/templates/index.html`)
- [x] T027 [US1] timer.js 생성 — setInterval 카운트다운, 프로그래스바 업데이트, 탭 제목 연동, API 호출 (start/pause/sync) (`src/main/resources/static/js/timer.js`)
- [x] T028 [US1] style.css 생성 — 타이머 레이아웃, SVG 프로그래스바 스타일, 버튼 스타일, 모드별 색상 (`src/main/resources/static/css/style.css`)
- [x] T029 [US1] 세션 이벤트 구조화 로깅 추가 — 시작/일시정지 이벤트 로깅 (`src/main/kotlin/com/example/speckittest/service/PomodoroSessionService.kt`)

**체크포인트**: 브라우저에서 타이머 시작/일시정지/재개가 동작하고, 탭 제목에 남은 시간이 표시된다

---

## Phase 4: 사용자 스토리 2 — 세션 자동 전환 (Priority: P1)

**목표**: 뽀모도로 완료 → 짧은 휴식, 휴식 완료 → 뽀모도로 자동 전환. N회 후 긴 휴식. 알림 표시. 세션 카운터 표시. 재시작 기능.

**독립 테스트**: 기본 설정으로 뽀모도로 → 짧은 휴식 → 뽀모도로 전환이 올바르게 이루어지고, 4회 후 긴 휴식이 시작된다.

### 테스트 (US2) — 테스트 먼저 작성, 실패 확인 후 구현 ⚠️

- [x] T030 [P] [US2] PomodoroSessionService 전환 테스트 추가 — completeSession 모드 전환, 긴 휴식 간격, 카운터 증가, 리셋 로직 (`src/test/kotlin/com/example/speckittest/service/PomodoroSessionServiceTest.kt`)
- [x] T031 [P] [US2] SessionApiController 전환 테스트 추가 — POST complete/reset 엔드포인트, 알림 응답 검증 (`src/test/kotlin/com/example/speckittest/controller/SessionApiControllerTest.kt`)
- [x] T032 [P] [US2] SessionHistoryRepository 테스트 작성 — 이력 저장 및 조회 (`src/test/kotlin/com/example/speckittest/repository/SessionHistoryRepositoryTest.kt`)

### 구현 (US2)

- [x] T033 [P] [US2] SessionTransitionResponse DTO 생성 — SessionResponse 확장 + notification (message, previousMode, nextMode) (`src/main/kotlin/com/example/speckittest/dto/SessionTransitionResponse.kt`)
- [x] T034 [US2] PomodoroSessionService에 completeSession 로직 추가 — 모드 전환 규칙, 카운터 증가, 긴 휴식 간격 판단, SessionHistory 저장 (`src/main/kotlin/com/example/speckittest/service/PomodoroSessionService.kt`)
- [x] T035 [US2] PomodoroSessionService에 resetSession 로직 추가 — 모든 카운터 초기화, 기본 뽀모도로 모드 복귀 (`src/main/kotlin/com/example/speckittest/service/PomodoroSessionService.kt`)
- [x] T036 [US2] SessionApiController에 POST complete/reset 엔드포인트 추가 (`src/main/kotlin/com/example/speckittest/controller/SessionApiController.kt`)
- [x] T037 [US2] timer.js에 세션 완료 감지 및 전환 로직 추가 — 00:00 도달 시 complete API 호출, 알림 토스트 표시, 모드/카운터 UI 갱신, 자동 시작 처리 (`src/main/resources/static/js/timer.js`)
- [x] T038 [US2] index.html에 알림 토스트 영역 및 세션 재시작 버튼 추가 (`src/main/resources/templates/index.html`)
- [x] T039 [US2] style.css에 토스트 알림 스타일 및 모드별 배경 색상 전환 추가 (`src/main/resources/static/css/style.css`)
- [x] T040 [US2] 세션 전환/완료/리셋 이벤트 구조화 로깅 추가 (`src/main/kotlin/com/example/speckittest/service/PomodoroSessionService.kt`)

**체크포인트**: 뽀모도로 → 휴식 → 뽀모도로 전환이 동작하고, 알림이 표시되며, 세션 카운터가 정확하게 증가한다

---

## Phase 5: 사용자 스토리 3 — 작업 관리 (Priority: P2)

**목표**: 우측 패널에서 작업 추가/완료 토글/삭제/일괄 삭제를 수행하고, 데이터가 DB에 영구 저장된다.

**독립 테스트**: 작업을 추가/완료/삭제하고, 페이지 새로고침 후에도 데이터가 유지된다.

### 테스트 (US3) — 테스트 먼저 작성, 실패 확인 후 구현 ⚠️

- [x] T041 [P] [US3] TaskService 단위 테스트 작성 — 추가/토글/삭제/일괄삭제/목록조회 로직 (`src/test/kotlin/com/example/speckittest/service/TaskServiceTest.kt`)
- [x] T042 [P] [US3] TaskApiController 통합 테스트 작성 — GET/POST/PATCH/DELETE 엔드포인트 (`src/test/kotlin/com/example/speckittest/controller/TaskApiControllerTest.kt`)
- [x] T043 [P] [US3] TaskRepository 테스트 작성 — 정렬 조회, 완료 작업 일괄 삭제 (`src/test/kotlin/com/example/speckittest/repository/TaskRepositoryTest.kt`)

### 구현 (US3)

- [x] T044 [P] [US3] TaskRequest DTO 생성 — name 필드, 유효성 검증 (`src/main/kotlin/com/example/speckittest/dto/TaskRequest.kt`)
- [x] T045 [P] [US3] TaskResponse DTO 생성 — id, name, completed, displayOrder (`src/main/kotlin/com/example/speckittest/dto/TaskResponse.kt`)
- [x] T046 [US3] TaskService 생성 — getAllTasks, addTask, toggleTask, deleteTask, deleteCompletedTasks 로직 (`src/main/kotlin/com/example/speckittest/service/TaskService.kt`)
- [x] T047 [US3] TaskApiController 생성 — GET /api/v1/tasks, POST, PATCH toggle, DELETE 단건/completed 엔드포인트 (`src/main/kotlin/com/example/speckittest/controller/TaskApiController.kt`)
- [x] T048 [US3] index.html에 우측 작업 패널 추가 — 작업 목록, 체크박스, 삭제 버튼, "+ Add another task" 버튼, "Tasks N" 헤더, "완료된 작업 모두 삭제" 버튼 (`src/main/resources/templates/index.html`)
- [x] T049 [US3] timer.js에 작업 관리 JavaScript 로직 추가 — 작업 CRUD API 호출, DOM 업데이트, 개수 갱신 (`src/main/resources/static/js/timer.js`)
- [x] T050 [US3] style.css에 작업 패널 스타일 추가 — 2컬럼 레이아웃 (좌: 타이머, 우: 작업), 체크박스, 취소선, 삭제 버튼 (`src/main/resources/static/css/style.css`)

**체크포인트**: 작업 추가/완료 토글/삭제가 동작하고, 페이지 새로고침 후에도 데이터가 유지된다

---

## Phase 6: 사용자 스토리 4 — 타이머 설정 커스터마이징 (Priority: P3)

**목표**: 설정 패널에서 뽀모도로/짧은 휴식/긴 휴식 시간, 긴 휴식 간격, 자동 시작 토글(2개)을 변경하고 저장한다.

**독립 테스트**: 설정을 변경하면 다음 세션부터 변경된 시간으로 타이머가 실행된다.

### 테스트 (US4) — 테스트 먼저 작성, 실패 확인 후 구현 ⚠️

- [x] T051 [P] [US4] SettingsService 단위 테스트 작성 — 설정 조회/업데이트, 유효성 검증 (1~120분, 1~10 간격) (`src/test/kotlin/com/example/speckittest/service/SettingsServiceTest.kt`)
- [x] T052 [P] [US4] SettingsApiController 통합 테스트 작성 — GET/PUT 엔드포인트, 유효성 검증 에러 응답 (`src/test/kotlin/com/example/speckittest/controller/SettingsApiControllerTest.kt`)

### 구현 (US4)

- [x] T053 [P] [US4] SettingsRequest DTO 생성 — 6개 필드, 범위 유효성 검증 어노테이션 (`src/main/kotlin/com/example/speckittest/dto/SettingsRequest.kt`)
- [x] T054 [P] [US4] SettingsResponse DTO 생성 — 6개 필드 (`src/main/kotlin/com/example/speckittest/dto/SettingsResponse.kt`)
- [x] T055 [US4] SettingsService에 updateSettings 로직 추가 — 유효성 검증, 범위 클램핑, 저장 (`src/main/kotlin/com/example/speckittest/service/SettingsService.kt`)
- [x] T056 [US4] SettingsApiController 생성 — GET /api/v1/settings, PUT /api/v1/settings 엔드포인트 (`src/main/kotlin/com/example/speckittest/controller/SettingsApiController.kt`)
- [x] T057 [US4] index.html에 설정 패널 추가 — 시간 입력 필드 3개, 긴 휴식 간격 입력, 자동 시작 토글 2개, 저장 버튼 (`src/main/resources/templates/index.html`)
- [x] T058 [US4] timer.js에 설정 관리 JavaScript 로직 추가 — 설정 GET/PUT API 호출, 폼 데이터 바인딩, 입력값 범위 검증 (`src/main/resources/static/js/timer.js`)
- [x] T059 [US4] style.css에 설정 패널 스타일 추가 — 모달/사이드 패널, 입력 필드, 토글 스위치 (`src/main/resources/static/css/style.css`)

**체크포인트**: 설정 변경 후 다음 세션에서 변경된 시간이 적용되고, 자동 시작 토글이 동작한다

---

## Phase 7: 마무리 및 횡단 관심사

**목적**: 전체 스토리에 걸친 개선, Docker화, 문서화

- [x] T060 [P] Dockerfile 생성 — 멀티스테이지 빌드, non-root 사용자, 헬스체크 (`Dockerfile`)
- [x] T061 [P] docker-compose.yml 생성 — 앱 서비스, 환경 변수 설정, 포트 매핑 (`docker-compose.yml`)
- [x] T062 [P] 테스트용 application-test.properties 생성 — 테스트 전용 H2 설정 (`src/test/resources/application-test.properties`)
- [x] T063 전체 테스트 실행 및 누락된 테스트 케이스 보완 (`./gradlew test`)
- [x] T064 API 요청/응답 구조화 로깅 필터 또는 인터셉터 추가 (`src/main/kotlin/com/example/speckittest/config/LoggingInterceptor.kt`)
- [x] T065 quickstart.md 검증 — 로컬 실행 및 Docker 실행 절차 확인 (`specs/001-pomodoro-timer/quickstart.md`)

---

## 의존성 및 실행 순서

### 페이즈 의존성

- **셋업 (Phase 1)**: 의존성 없음 — 즉시 시작 가능
- **기반 구축 (Phase 2)**: Phase 1 완료 필요 — 모든 스토리를 차단
- **사용자 스토리 (Phase 3~6)**: Phase 2 완료 필요
  - 스토리 간 병렬 진행 가능 (인력 충분 시)
  - 또는 우선순위 순서대로 순차 진행 (P1 → P1 → P2 → P3)
- **마무리 (Phase 7)**: 모든 스토리 완료 필요

### 사용자 스토리 의존성

- **US1 (P1) 타이머 실행**: Phase 2 완료 후 시작 — 다른 스토리에 의존 없음
- **US2 (P1) 세션 전환**: US1 완료 필요 (타이머 기반 위에 전환 로직 추가)
- **US3 (P2) 작업 관리**: Phase 2 완료 후 시작 — US1/US2와 독립적으로 진행 가능
- **US4 (P3) 설정**: Phase 2 완료 후 시작 — US1/US2와 독립적으로 진행 가능 (단, 설정 적용은 US1 타이머와 연동)

### 각 스토리 내부 순서

- 테스트 먼저 작성하고 실패를 확인한다
- 모델/DTO → 서비스 → 컨트롤러 → UI 순서
- 핵심 구현 → 통합 → 로깅

### 병렬 기회

- Phase 2의 모든 [P] 태스크 (엔티티/리포지토리) 동시 진행 가능
- Phase 3~6 내 테스트 태스크 [P] 동시 진행 가능
- US3 (작업 관리)와 US1/US2 (타이머/전환)를 병렬 진행 가능
- US4 (설정)와 US3 (작업 관리)를 병렬 진행 가능

---

## 병렬 실행 예시: Phase 2

```bash
# 모든 엔티티를 동시에 생성:
Task: "Settings JPA 엔티티 생성 (T008)"
Task: "PomodoroSession JPA 엔티티 생성 (T009)"
Task: "SessionHistory JPA 엔티티 생성 (T010)"
Task: "Task JPA 엔티티 생성 (T011)"

# 모든 리포지토리를 동시에 생성:
Task: "SettingsRepository 생성 (T012)"
Task: "PomodoroSessionRepository 생성 (T013)"
Task: "SessionHistoryRepository 생성 (T014)"
Task: "TaskRepository 생성 (T015)"
```

---

## 구현 전략

### MVP 우선 (US1만)

1. Phase 1: 셋업 완료
2. Phase 2: 기반 구축 완료 (중요 — 모든 스토리 차단)
3. Phase 3: US1 타이머 실행 완료
4. **중단 및 검증**: US1 독립 테스트 수행
5. 준비되면 배포/데모

### 점진적 전달

1. 셋업 + 기반 → 기반 완료
2. US1 추가 → 독립 테스트 → 배포/데모 (MVP!)
3. US2 추가 → 독립 테스트 → 배포/데모
4. US3 추가 → 독립 테스트 → 배포/데모
5. US4 추가 → 독립 테스트 → 배포/데모
6. 각 스토리가 이전 스토리를 깨뜨리지 않고 가치를 추가한다

### 병렬 팀 전략

여러 개발자가 있는 경우:

1. 팀이 함께 셋업 + 기반 완료
2. 기반 완료 후:
   - 개발자 A: US1 → US2 (순차 — US2가 US1에 의존)
   - 개발자 B: US3 (작업 관리 — 독립적)
   - 개발자 C: US4 (설정 — 독립적)
3. 각 스토리가 독립적으로 완료되고 통합된다

---

## 참고 사항

- [P] 태스크 = 서로 다른 파일, 의존성 없음
- [Story] 라벨은 태스크를 특정 스토리에 매핑하여 추적성 제공
- 각 스토리는 독립적으로 완료 및 테스트 가능
- 테스트가 실패하는 것을 확인한 후 구현 시작
- 각 태스크 또는 논리적 그룹 완료 후 커밋
- 체크포인트에서 멈추고 스토리를 독립적으로 검증
- 금지: 모호한 태스크, 같은 파일 충돌, 스토리 간 독립성을 깨는 교차 의존성
