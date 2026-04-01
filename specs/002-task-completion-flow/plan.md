# 구현 계획: 뽀모도로 작업 완료 플로우

**Branch**: `002-task-completion-flow` | **Date**: 2026-04-01 | **Spec**: [spec.md](./spec.md)
**Input**: Feature specification from `/specs/002-task-completion-flow/spec.md`

## 요약

기존 뽀모도로 타이머의 세션 완료 이벤트와 작업 관리를 연동한다. 뽀모도로 세션 완료 시 작업에 자동 취소선을 표시하고, 긴 휴식 시작 시 취소선 작업을 자동 삭제하면서 완료 요약 모달을 표시한다. Task 엔티티에 `strikethrough` 필드를 추가하고, 세션 완료 API 응답에 취소선/삭제 정보를 포함하며, 클라이언트 JavaScript에서 UI 업데이트와 모달 표시를 처리한다.

## 기술 컨텍스트

**Language/Version**: Kotlin 2.2.21 (JDK 17 toolchain)
**Primary Dependencies**: Spring Boot 4.0.5, Spring WebMVC, Spring Data JPA, Thymeleaf, Jackson Kotlin Module
**Storage**: H2 Database (인메모리 모드)
**Testing**: JUnit 5 + Spring Boot Test + MockMvc
**Target Platform**: 데스크톱 웹 브라우저 (서버: JVM 17)
**Project Type**: web-service (서버 사이드 렌더링)
**Performance Goals**: 세션 완료 API 응답 500ms 이내, 클라이언트 UI 업데이트 1초 이내
**Constraints**: SPA 프레임워크 금지, 외부 SaaS 의존성 금지, 동기식 WebMVC 유지
**Scale/Scope**: 기존 Task 엔티티 확장, 세션 완료 API 확장, 모달 UI 추가

## 헌법 검증 (Constitution Check)

*GATE: Phase 0 리서치 전 통과 필수. Phase 1 설계 후 재검증.*

| 원칙 | 검증 항목 | 상태 |
|------|-----------|------|
| I. 테스트 우선 개발 | TaskService 취소선/삭제 로직에 대한 단위 테스트, API 통합 테스트 작성 | ✅ 통과 |
| II. RESTful API 설계 | 기존 세션 완료 API 응답 확장, 새 작업 취소선 토글 API 추가, JSON 응답 | ✅ 통과 |
| III. 계층 분리 | 취소선/삭제 비즈니스 로직은 Service 계층, API 처리는 Controller 계층 | ✅ 통과 |
| IV. Kotlin 코딩 규칙 | data class DTO, val 우선, !! 금지 | ✅ 통과 |
| V. 데이터베이스 관리 | Task 테이블에 strikethrough 컬럼 추가, schema.sql 업데이트 | ✅ 통과 |
| VI. Docker 컨테이너화 | 기존 Docker 설정 변경 불필요 | ✅ 통과 |
| VII. 단순성 원칙 | 기존 엔티티에 필드 1개 추가, 기존 서비스에 메서드 추가로 최소 변경 | ✅ 통과 |
| VIII. 관찰 가능성 | 자동 취소선/삭제 이벤트 로깅 | ✅ 통과 |

## 프로젝트 구조

### 문서 (이 기능)

```text
specs/002-task-completion-flow/
├── plan.md              # 이 파일
├── research.md          # Phase 0 산출물
├── data-model.md        # Phase 1 산출물
├── quickstart.md        # Phase 1 산출물
├── contracts/           # Phase 1 산출물 (REST API 계약)
└── tasks.md             # Phase 2 산출물 (/speckit.tasks 명령)
```

### 소스 코드 (변경 대상)

```text
src/main/kotlin/com/example/speckittest/
├── domain/
│   └── Task.kt                        # strikethrough 필드 추가 (수정)
├── repository/
│   └── TaskRepository.kt              # 취소선 관련 쿼리 메서드 추가 (수정)
├── service/
│   ├── TaskService.kt                 # 취소선/삭제 비즈니스 로직 추가 (수정)
│   └── PomodoroSessionService.kt      # 세션 완료 시 TaskService 연동 (수정)
├── controller/
│   └── TaskApiController.kt           # 취소선 토글 API 추가 (수정)
├── dto/
│   ├── TaskResponse.kt                # strikethrough 필드 추가 (수정)
│   ├── SessionTransitionResponse.kt   # 취소선/삭제 작업 정보 추가 (수정)
│   └── CompletedTasksSummary.kt       # 완료 작업 요약 DTO (신규)

src/main/resources/
├── schema.sql                         # task 테이블 strikethrough 컬럼 추가 (수정)
├── templates/
│   └── index.html                     # 모달 HTML 추가 (수정)
└── static/
    ├── css/
    │   └── style.css                  # 취소선 스타일, 모달 스타일 추가 (수정)
    └── js/
        └── timer.js                   # 취소선 UI 업데이트, 모달 로직 추가 (수정)

src/test/kotlin/com/example/speckittest/
├── service/
│   ├── TaskServiceTest.kt             # 취소선/삭제 테스트 추가 (수정)
│   └── PomodoroSessionServiceTest.kt  # 세션 완료 연동 테스트 추가 (수정)
└── controller/
    └── TaskApiControllerTest.kt       # 취소선 토글 API 테스트 추가 (수정)
```

**구조 결정**: 기존 001-pomodoro-timer의 프로젝트 구조를 그대로 유지한다. 새 파일은 `CompletedTasksSummary.kt` DTO 1개만 추가하고, 나머지는 모두 기존 파일을 수정한다. 단순성 원칙에 따라 최소한의 변경으로 기능을 구현한다.

## 복잡성 추적

> 헌법 검증에서 위반 사항 없음 — 해당 없음