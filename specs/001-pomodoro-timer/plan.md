# 구현 계획: 뽀모도로 타이머 웹서비스

**Branch**: `001-pomodoro-timer` | **Date**: 2026-03-31 | **Spec**: [spec.md](./spec.md)
**Input**: Feature specification from `/specs/001-pomodoro-timer/spec.md`

## 요약

Kotlin + Spring Boot 4.0.5 기반의 뽀모도로 타이머 웹서비스를 구현한다. H2 인메모리 데이터베이스로 세션/작업/설정 데이터를 영구 저장하고, Thymeleaf 서버 사이드 렌더링으로 UI를 제공한다. 타이머 카운트다운은 클라이언트 JavaScript로 처리하며, 세션 상태 관리는 RESTful API를 통해 서버와 동기화한다.

## 기술 컨텍스트

**Language/Version**: Kotlin 2.2.21 (JDK 17 toolchain)
**Primary Dependencies**: Spring Boot 4.0.5, Spring WebMVC, Spring Data JPA, Thymeleaf, Jackson Kotlin Module
**Storage**: H2 Database (인메모리 모드, 파일 모드 전환 가능)
**Testing**: JUnit 5 + Spring Boot Test + MockMvc
**Target Platform**: 데스크톱 웹 브라우저 (서버: JVM 17)
**Project Type**: web-service (서버 사이드 렌더링)
**Performance Goals**: 페이지 로드 3초 이내, API 응답 500ms 이내
**Constraints**: SPA 프레임워크 금지, 외부 SaaS 의존성 금지, 동기식 WebMVC 유지
**Scale/Scope**: 단일 사용자, 4개 화면 (타이머, 작업 패널, 설정, 알림)

## 헌법 검증 (Constitution Check)

*GATE: Phase 0 리서치 전 통과 필수. Phase 1 설계 후 재검증.*

| 원칙 | 검증 항목 | 상태 |
|------|-----------|------|
| I. 테스트 우선 개발 | 모든 기능에 단위/통합 테스트 작성 계획 포함 | ✅ 통과 |
| II. RESTful API 설계 | API 경로 복수형 명사, 버전 포함, JSON 응답, 일관된 에러 구조 | ✅ 통과 |
| III. 계층 분리 | Controller → Service → Repository 계층 구조 준수 | ✅ 통과 |
| IV. Kotlin 코딩 규칙 | data class DTO, `!!` 금지, val 우선, 확장 함수 활용 | ✅ 통과 |
| V. 데이터베이스 관리 | H2 인메모리, 명시적 테이블/컬럼명, ddl-auto validate | ✅ 통과 |
| VI. Docker 컨테이너화 | Dockerfile + docker-compose.yml 제공 계획 | ✅ 통과 |
| VII. 단순성 원칙 | 요구사항에 명시된 기능만 구현, 과도한 추상화 배제 | ✅ 통과 |
| VIII. 관찰 가능성 | 구조화된 로깅, 세션 이벤트 로깅, Actuator 엔드포인트 | ✅ 통과 |

## 프로젝트 구조

### 문서 (이 기능)

```text
specs/001-pomodoro-timer/
├── plan.md              # 이 파일
├── research.md          # Phase 0 산출물
├── data-model.md        # Phase 1 산출물
├── quickstart.md        # Phase 1 산출물
├── contracts/           # Phase 1 산출물 (REST API 계약)
└── tasks.md             # Phase 2 산출물 (/speckit.tasks 명령)
```

### 소스 코드 (리포지토리 루트)

```text
src/main/kotlin/com/example/speckittest/
├── SpecKitTestApplication.kt          # Spring Boot 메인 애플리케이션
├── domain/
│   ├── PomodoroSession.kt             # 세션 엔티티
│   ├── SessionHistory.kt              # 세션 이력 엔티티
│   ├── Task.kt                        # 작업 엔티티
│   ├── Settings.kt                    # 설정 엔티티
│   ├── TimerMode.kt                   # 타이머 모드 enum
│   └── SessionStatus.kt              # 세션 상태 enum
├── repository/
│   ├── PomodoroSessionRepository.kt
│   ├── SessionHistoryRepository.kt
│   ├── TaskRepository.kt
│   └── SettingsRepository.kt
├── service/
│   ├── PomodoroSessionService.kt      # 세션 비즈니스 로직
│   ├── TaskService.kt                 # 작업 관리 로직
│   └── SettingsService.kt             # 설정 관리 로직
├── controller/
│   ├── PageController.kt              # Thymeleaf 페이지 렌더링
│   ├── SessionApiController.kt        # 세션 REST API
│   ├── TaskApiController.kt           # 작업 REST API
│   └── SettingsApiController.kt       # 설정 REST API
├── dto/
│   ├── SessionResponse.kt
│   ├── SessionTransitionResponse.kt
│   ├── TaskRequest.kt
│   ├── TaskResponse.kt
│   ├── SettingsRequest.kt
│   ├── SettingsResponse.kt
│   └── ErrorResponse.kt
└── config/
    └── DataInitializer.kt             # 기본 설정 초기화

src/main/resources/
├── application.properties             # 앱 설정
├── schema.sql                         # DB 스키마
├── data.sql                           # 초기 데이터
├── templates/
│   └── index.html                     # Thymeleaf 메인 페이지
└── static/
    ├── css/
    │   └── style.css                  # 스타일시트
    └── js/
        └── timer.js                   # 타이머 클라이언트 로직

src/test/kotlin/com/example/speckittest/
├── SpecKitTestApplicationTests.kt
├── service/
│   ├── PomodoroSessionServiceTest.kt
│   ├── TaskServiceTest.kt
│   └── SettingsServiceTest.kt
├── controller/
│   ├── SessionApiControllerTest.kt
│   ├── TaskApiControllerTest.kt
│   └── SettingsApiControllerTest.kt
└── repository/
    ├── PomodoroSessionRepositoryTest.kt
    ├── TaskRepositoryTest.kt
    └── SettingsRepositoryTest.kt
```

**구조 결정**: Spring Boot 단일 프로젝트 구조를 사용한다. Thymeleaf SSR로 프론트엔드를 제공하므로 별도 프론트엔드 프로젝트가 불필요하다. 패키지는 `domain`, `repository`, `service`, `controller`, `dto`, `config`로 계층별 구성한다.

## 복잡성 추적

> 헌법 검증에서 위반 사항 없음 — 해당 없음
