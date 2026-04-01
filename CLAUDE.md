# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## 언어 규칙

- 명세서, 기능 설명, 리뷰 요청, 히스토리 기록 등 모든 문서는 **반드시 한국어**로 작성한다.
- 코드 주석은 한국어로 작성한다.
- 변수명, 클래스명, 메서드명 등 코드 식별자는 영어를 사용한다.

## Project Overview

Spring Boot 4.0.5 web application written in Kotlin, using Gradle (Kotlin DSL) as the build system. Java 17 toolchain. Package: `com.example.speckittest`.

## Build & Development Commands

```bash
# Build
./gradlew build

# Run the application
./gradlew bootRun

# Run all tests
./gradlew test

# Run a single test class
./gradlew test --tests "com.example.speckittest.SpecKitTestApplicationTests"

# Run a single test method
./gradlew test --tests "com.example.speckittest.SpecKitTestApplicationTests.contextLoads"

# Clean build
./gradlew clean build
```

## Tech Stack

- **Kotlin 2.2.21** with Spring plugin (`kotlin("plugin.spring")`)
- **Spring Boot 4.0.5** with WebMVC starter
- **Jackson Kotlin module** for JSON serialization
- **JUnit 5** for testing via `spring-boot-starter-webmvc-test`
- **Gradle 9.4.1** wrapper

## Spec-Kit Integration

This project uses [Spec-Kit](https://github.com/specify) for specification-driven development. Custom Claude Code commands are in `.claude/commands/speckit.*.md` for workflows like `/speckit.specify`, `/speckit.plan`, `/speckit.implement`, `/speckit.tasks`, etc. The `.specify/` directory contains templates, scripts, and project memory for Spec-Kit workflows.

## Active Technologies
- Kotlin 2.2.21 (JDK 17 toolchain) + Spring Boot 4.0.5, Spring WebMVC, Spring Data JPA, Thymeleaf, Jackson Kotlin Module (001-pomodoro-timer)
- H2 Database (인메모리 모드, 파일 모드 전환 가능) (001-pomodoro-timer)
- H2 Database (인메모리 모드) (002-task-completion-flow)

## Recent Changes
- 001-pomodoro-timer: Added Kotlin 2.2.21 (JDK 17 toolchain) + Spring Boot 4.0.5, Spring WebMVC, Spring Data JPA, Thymeleaf, Jackson Kotlin Module

---

## 개발 워크플로우

### 핵심 원칙

1. **기능 단위 분해 우선**: 요구사항을 받으면 바로 구현하지 않는다. 먼저 독립적인 기능 단위로 분해한다.
2. **한 번에 하나씩**: 하나의 기능에 대해 명세 → 승인 → 구현 → 승인 사이클을 완료한 후 다음 기능으로 넘어간다.
3. **승인 없이 진행 금지**: 각 단계에서 반드시 사용자 확인을 받은 후 다음 단계로 진행한다.
4. **히스토리 기록 필수**: 모든 진행 상황과 변경 사항을 기록한다.

### 진행 절차

#### Step 1. 기능 분해

요구사항을 받으면 아래 형식으로 기능 목록을 먼저 제시한다:

```
## 기능 분해 결과
 
| # | 기능명 | 설명 | 선행 기능 |
|---|--------|------|-----------|
| 1 | 어드민 쿠폰 등록 | 쿠폰 생성 API + 등록 화면 | 없음 |
| 2 | 어드민 쿠폰 리스트 | 쿠폰 목록 조회 API + 화면 | 1 |
| ...| | | |
 
이 순서로 진행할까요? 수정할 부분이 있으면 말씀해주세요.
```

사용자가 순서를 확인/수정한 후에만 다음으로 넘어간다.

#### Step 2. 기능별 명세 작성

한 기능씩 아래 구조로 명세를 작성하고 승인을 요청한다:

```
## [기능명] 명세서
 
### 개요
- 기능 설명 (한 줄 요약)
- 사용자 스토리: ~로서, ~하고 싶다, ~하기 위해
 
### API 설계
- 엔드포인트, HTTP 메서드, 요청/응답 구조
 
### 데이터 모델
- 엔티티, 필드, 제약조건
 
### 비즈니스 규칙
- 유효성 검증, 예외 처리, 엣지 케이스
 
### 테스트 시나리오
- 정상 케이스, 실패 케이스
 
이 명세로 구현을 진행할까요?
```

#### Step 3. 구현

승인된 명세를 기반으로 구현한다. 구현 완료 후 변경된 파일 목록과 핵심 구현 사항을 요약해서 보여준다.

```
## [기능명] 구현 완료
 
### 변경된 파일
- src/main/kotlin/.../CouponController.kt (신규)
- src/main/kotlin/.../CouponService.kt (신규)
- ...
 
### 핵심 구현 사항
- (주요 결정 사항이나 특이 사항)
 
### 테스트 결과
- (빌드/테스트 통과 여부)
 
확인해주세요. 수정할 부분이 있으면 말씀해주세요.
```

#### Step 4. 수정 반영

수정 요청이 있으면 반영하고, 무엇을 왜 바꿨는지 요약한다. 수정 이력은 히스토리에 자동 기록된다.

#### Step 5. 다음 기능으로 이동

현재 기능이 승인되면 히스토리를 업데이트하고, 다음 기능의 Step 2로 넘어간다.
 
---

### 히스토리 관리

모든 기능의 진행 상황은 `docs/dev-history.md` 파일에 기록한다. 이 파일이 없으면 자동 생성한다.

#### 히스토리 파일 형식

```markdown
# 개발 히스토리
 
## 프로젝트: [프로젝트명]
- 시작일: YYYY-MM-DD
- 전체 기능 수: N
- 완료 기능 수: M
 
---
 
### 기능 1: [기능명]
- 상태: 완료 ✅ | 구현중 🔨 | 명세작성 📝 | 대기 ⏳
- 명세 승인: YYYY-MM-DD
- 구현 완료: YYYY-MM-DD
 
#### 수정 이력
| 날짜 | 변경 내용 | 사유 |
|------|-----------|------|
| YYYY-MM-DD | 할인율 필드 타입 변경 (Int → BigDecimal) | 소수점 할인율 지원 필요 |
 
---
 
### 기능 2: [기능명]
...
```

#### 히스토리 기록 규칙
- 기능 명세 승인 시 해당 기능 섹션을 생성한다.
- 구현 완료 시 완료일을 기록한다.
- 수정이 발생할 때마다 수정 이력 테이블에 추가한다.
- 새 기능 시작 시 이전 기능 상태를 업데이트한다.
