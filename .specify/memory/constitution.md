<!--
  Sync Impact Report
  ==================
  Version change: 0.0.0 → 1.0.0 (Initial ratification)
  
  Modified principles: N/A (initial creation)
  
  Added sections:
    - Core Principles (I ~ VIII)
    - 기술 스택 제약사항
    - 개발 워크플로우
    - Governance
  
  Removed sections: N/A
  
  Templates requiring updates:
    - .specify/templates/plan-template.md ✅ aligned (Constitution Check section present)
    - .specify/templates/spec-template.md ✅ aligned (requirements/scenarios structure compatible)
    - .specify/templates/tasks-template.md ✅ aligned (phase-based task structure compatible)
  
  Follow-up TODOs: None
-->

# 뽀모도로 타이머 웹서비스 Constitution

## Core Principles

### I. 테스트 우선 개발 (NON-NEGOTIABLE)

모든 기능 구현은 반드시 테스트를 먼저 작성한 후 진행한다.

- 모든 새로운 기능은 반드시 Red-Green-Refactor 사이클을 따라야 한다
- 테스트가 실패하는 것을 확인한 후에만 구현 코드를 작성해야 한다
- 단위 테스트는 서비스 계층과 도메인 로직을 반드시 커버해야 한다
- 통합 테스트는 API 엔드포인트와 데이터베이스 연동을 반드시 검증해야 한다
- 테스트 없는 코드는 코드 리뷰를 통과할 수 없다

### II. RESTful API 설계

모든 API는 RESTful 원칙을 엄격히 준수한다.

- HTTP 메서드는 의미에 맞게 사용해야 한다 (GET: 조회, POST: 생성, PUT: 전체 수정, PATCH: 부분 수정, DELETE: 삭제)
- 응답은 반드시 적절한 HTTP 상태 코드를 반환해야 한다
- 요청/응답 본문은 반드시 JSON 형식이어야 한다
- API 경로는 복수형 명사를 사용해야 한다 (예: `/api/pomodoros`, `/api/tasks`)
- API 버전 관리를 위해 경로에 버전을 포함해야 한다 (예: `/api/v1/`)
- 에러 응답은 일관된 구조를 따라야 한다 (code, message, details 필드 포함)

### III. 계층 분리 아키텍처

코드는 명확한 계층 구조를 따르며, 각 계층의 책임을 엄격히 분리한다.

- **Controller 계층**: HTTP 요청/응답 처리만 담당한다. 비즈니스 로직을 포함해서는 안 된다
- **Service 계층**: 비즈니스 로직을 담당한다. 트랜잭션 관리는 이 계층에서 수행한다
- **Repository 계층**: 데이터 접근만 담당한다. Spring Data JPA를 활용한다
- **Domain/Entity 계층**: 도메인 모델을 정의한다. JPA 엔티티와 비즈니스 규칙을 포함한다
- **DTO 계층**: 계층 간 데이터 전달 객체를 정의한다. 엔티티를 직접 API 응답으로 노출해서는 안 된다
- 상위 계층은 하위 계층만 의존해야 한다 (Controller → Service → Repository)
- 순환 의존은 절대 허용하지 않는다

### IV. Kotlin 코딩 규칙

Kotlin 언어의 특성을 최대한 활용하되, 일관된 코딩 스타일을 유지한다.

- data class를 DTO와 값 객체에 반드시 활용해야 한다
- nullable 타입은 최소화하고, null 안전성을 반드시 보장해야 한다
- `!!` (non-null assertion) 연산자는 사용을 금지한다. 대신 `?.let`, `?:`, `requireNotNull`을 사용한다
- 확장 함수를 활용하여 유틸리티 로직을 깔끔하게 구성해야 한다
- `var`보다 `val`을 우선적으로 사용해야 한다 (불변성 우선)
- 함수형 컬렉션 API (`map`, `filter`, `fold` 등)를 적극 활용해야 한다
- 패키지 구조는 `com.example.speckittest` 하위에 기능별로 구성한다

### V. 데이터베이스 관리

H2 데이터베이스를 활용하되, 향후 운영 환경 전환을 고려한 설계를 한다.

- 개발/테스트 환경에서는 H2 인메모리 모드를 사용한다
- Docker 환경에서는 H2 파일 모드 또는 외부 DB로 전환 가능하도록 설계한다
- 스키마 변경은 반드시 마이그레이션 스크립트로 관리해야 한다
- JPA 엔티티에는 반드시 명시적 테이블명과 컬럼명을 지정해야 한다
- `ddl-auto`는 개발 환경에서만 `validate` 또는 `update`를 허용하고, 운영 환경에서는 `none`으로 설정해야 한다
- 인덱스는 쿼리 패턴에 따라 명시적으로 선언해야 한다

### VI. Docker 컨테이너화

애플리케이션은 Docker를 통해 일관된 환경에서 빌드 및 배포되어야 한다.

- 멀티스테이지 빌드를 사용하여 이미지 크기를 최소화해야 한다
- Dockerfile은 프로젝트 루트에 위치해야 한다
- docker-compose.yml을 통해 로컬 개발 환경을 정의해야 한다
- 환경 변수를 통한 설정 주입을 반드시 지원해야 한다
- 컨테이너는 non-root 사용자로 실행해야 한다
- 헬스체크 엔드포인트(`/actuator/health`)를 반드시 제공해야 한다

### VII. 단순성 원칙 (YAGNI)

필요한 것만 구현하고, 과도한 추상화를 경계한다.

- 현재 요구사항에 없는 기능을 미리 구현해서는 안 된다
- 디자인 패턴은 실제 문제를 해결할 때만 적용한다
- 하나의 기능에 하나의 구현 방식을 사용한다 (중복 경로 금지)
- 설정보다 관례(Convention over Configuration)를 따른다
- 코드 줄 수가 적을수록 좋다 — 단, 가독성을 해치지 않는 범위 내에서
- 복잡한 로직에는 간결하고 명확한 주석을 반드시 달아야 한다

### VIII. 관찰 가능성 (Observability)

시스템의 동작 상태를 항상 파악할 수 있어야 한다.

- 모든 API 요청/응답에 대해 구조화된 로깅(Structured Logging)을 적용해야 한다
- 에러 발생 시 충분한 컨텍스트와 함께 로깅해야 한다
- Spring Boot Actuator를 활용하여 상태 모니터링 엔드포인트를 제공해야 한다
- 뽀모도로 세션 시작/종료/중단 이벤트는 반드시 로깅해야 한다

## 기술 스택 제약사항

### 필수 기술 스택

| 구분 | 기술 | 버전 |
|------|------|------|
| 언어 | Kotlin | 2.2.21 |
| 프레임워크 | Spring Boot | 4.0.5 |
| 빌드 도구 | Gradle (Kotlin DSL) | 9.4.1 |
| 데이터베이스 | H2 Database | 최신 안정 버전 |
| ORM | Spring Data JPA | Spring Boot 호환 버전 |
| JSON 직렬화 | Jackson Kotlin Module | Spring Boot 호환 버전 |
| 테스트 | JUnit 5 + Spring Boot Test | Spring Boot 호환 버전 |
| 컨테이너 | Docker + Docker Compose | 최신 안정 버전 |
| Java 툴체인 | JDK | 17 |

### 금지 사항

- 승인 없이 위 스택 외의 프레임워크나 라이브러리를 추가해서는 안 된다
- JavaScript/TypeScript 프론트엔드 프레임워크를 도입해서는 안 된다 (서버 사이드 렌더링 또는 Thymeleaf 사용)
- 외부 SaaS 서비스에 대한 런타임 의존성을 추가해서는 안 된다
- Kotlin 코루틴이나 WebFlux는 현재 스코프에서 사용하지 않는다 (동기식 WebMVC 유지)

## 개발 워크플로우

### 브랜치 전략

- `master` 브랜치는 항상 배포 가능한 상태를 유지해야 한다
- 기능 개발은 `feature/기능명` 브랜치에서 진행한다
- 버그 수정은 `fix/버그명` 브랜치에서 진행한다
- 브랜치 머지 전 반드시 모든 테스트가 통과해야 한다

### 커밋 규칙

- 커밋 메시지는 [Conventional Commits](https://www.conventionalcommits.org/) 형식을 따른다
- 형식: `type(scope): description`
- 허용 타입: `feat`, `fix`, `docs`, `style`, `refactor`, `test`, `chore`, `build`
- 하나의 커밋은 하나의 논리적 변경만 포함해야 한다

### 코드 리뷰 기준

- 모든 코드는 헌법의 원칙을 준수하는지 검증해야 한다
- 테스트 커버리지가 감소하는 변경은 허용하지 않는다
- 새로운 의존성 추가 시 반드시 사유를 문서화해야 한다

## Governance

이 헌법은 프로젝트의 모든 개발 활동에 우선하는 최상위 규범이다.

- 모든 PR과 코드 리뷰는 반드시 이 헌법의 원칙 준수 여부를 검증해야 한다
- 헌법의 수정은 반드시 문서화되어야 하며, 수정 사유와 영향 범위를 명시해야 한다
- 헌법 수정 시 관련된 모든 템플릿과 가이드 문서의 정합성을 확인해야 한다
- 버전 관리는 Semantic Versioning을 따른다:
  - MAJOR: 원칙의 삭제 또는 호환되지 않는 재정의
  - MINOR: 새로운 원칙/섹션 추가 또는 기존 가이드의 실질적 확장
  - PATCH: 문구 수정, 오탈자 교정, 비의미적 개선
- 복잡성은 반드시 정당화되어야 한다 — 단순한 대안이 존재하면 단순한 쪽을 선택한다
- 런타임 개발 가이드는 `CLAUDE.md` 파일을 참조한다

**Version**: 1.0.0 | **Ratified**: 2026-03-31 | **Last Amended**: 2026-03-31