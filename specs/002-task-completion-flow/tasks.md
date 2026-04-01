# Tasks: 뽀모도로 작업 완료 플로우

**Input**: Design documents from `/specs/002-task-completion-flow/`
**Prerequisites**: plan.md, spec.md, research.md, data-model.md, contracts/

**Tests**: 헌법 원칙 I (테스트 우선 개발, NON-NEGOTIABLE)에 따라 모든 기능에 테스트를 포함한다.

**Organization**: 사용자 스토리 기준으로 태스크를 그룹화하여 독립적 구현 및 테스트가 가능하도록 한다.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: 병렬 실행 가능 (다른 파일, 의존성 없음)
- **[Story]**: 해당 사용자 스토리 (US1, US2)
- 모든 태스크에 정확한 파일 경로 포함

---

## Phase 1: Setup (기반 변경)

**Purpose**: Task 엔티티 확장 및 기존 DTO 변경

- [x] T001 Task 엔티티에 strikethrough 필드 추가 in src/main/kotlin/com/example/speckittest/domain/Task.kt
- [x] T002 schema.sql에 task 테이블 strikethrough 컬럼 추가 in src/main/resources/schema.sql
- [x] T003 TaskResponse DTO에 strikethrough 필드 추가 in src/main/kotlin/com/example/speckittest/dto/TaskResponse.kt
- [x] T004 TaskService의 toResponse 매핑에 strikethrough 반영 in src/main/kotlin/com/example/speckittest/service/TaskService.kt

**Checkpoint**: Task 엔티티에 strikethrough 필드가 추가되고 기존 API 응답에 포함됨. 기존 테스트 통과 확인.

---

## Phase 2: Foundational (공통 DTO 및 인프라)

**Purpose**: 두 사용자 스토리에서 공유하는 DTO 생성

- [x] T005 [P] CompletedTasksSummary DTO 생성 (DeletedTaskInfo 포함) in src/main/kotlin/com/example/speckittest/dto/CompletedTasksSummary.kt
- [x] T006 [P] SessionTransitionResponse에 strikethroughTask, completedTasksSummary 필드 추가 in src/main/kotlin/com/example/speckittest/dto/SessionTransitionResponse.kt

**Checkpoint**: 공통 DTO 준비 완료. 사용자 스토리 구현 시작 가능.

---

## Phase 3: User Story 1 - 뽀모도로 완료 시 작업 자동 취소선 표시 (Priority: P1) 🎯 MVP

**Goal**: 뽀모도로 세션이 완료되고 휴식으로 전환될 때 작업 목록에서 순서대로 미완료 작업 하나에 자동 취소선을 표시한다.

**Independent Test**: 작업 3개 추가 후 뽀모도로 완료 시 첫 번째 미완료 작업에 취소선이 표시되는지 확인.

### Tests for User Story 1 ⚠️

> **NOTE: 테스트를 먼저 작성하고, 실패를 확인한 후 구현 진행**

- [x] T007 [P] [US1] TaskService.strikethroughNextTask() 단위 테스트 작성 in src/test/kotlin/com/example/speckittest/service/TaskServiceTest.kt
- [x] T008 [P] [US1] TaskService.toggleStrikethrough() 단위 테스트 작성 in src/test/kotlin/com/example/speckittest/service/TaskServiceTest.kt
- [x] T009 [P] [US1] PomodoroSessionService.completeSession() 취소선 연동 테스트 작성 in src/test/kotlin/com/example/speckittest/service/PomodoroSessionServiceTest.kt
- [x] T010 [P] [US1] PATCH /api/v1/tasks/{id}/strikethrough API 통합 테스트 작성 in src/test/kotlin/com/example/speckittest/controller/TaskApiControllerTest.kt

### Implementation for User Story 1

- [x] T011 [US1] TaskRepository에 취소선 관련 쿼리 메서드 추가 (findFirstByStrikethroughFalseAndCompletedFalseOrderByDisplayOrderAsc, findAllByStrikethroughTrue) in src/main/kotlin/com/example/speckittest/repository/TaskRepository.kt
- [x] T012 [US1] TaskService에 strikethroughNextTask() 메서드 구현 — 다음 미완료 작업에 취소선 적용, 대상 없으면 null 반환 in src/main/kotlin/com/example/speckittest/service/TaskService.kt
- [x] T013 [US1] TaskService에 toggleStrikethrough(id) 메서드 구현 — 취소선 토글 in src/main/kotlin/com/example/speckittest/service/TaskService.kt
- [x] T014 [US1] PomodoroSessionService.completeSession()에서 이전 모드가 POMODORO일 때 TaskService.strikethroughNextTask() 호출 및 응답에 포함 in src/main/kotlin/com/example/speckittest/service/PomodoroSessionService.kt
- [x] T015 [US1] TaskApiController에 PATCH /api/v1/tasks/{id}/strikethrough 엔드포인트 추가 in src/main/kotlin/com/example/speckittest/controller/TaskApiController.kt
- [x] T016 [US1] 취소선 CSS 스타일 추가 (text-decoration: line-through + opacity) in src/main/resources/static/css/style.css
- [x] T017 [US1] timer.js에서 세션 완료 응답의 strikethroughTask 처리 — 해당 작업 UI에 취소선 스타일 적용 in src/main/resources/static/js/timer.js
- [x] T018 [US1] timer.js에서 취소선 작업 클릭 시 PATCH /api/v1/tasks/{id}/strikethrough 호출 및 UI 업데이트 in src/main/resources/static/js/timer.js

**Checkpoint**: 뽀모도로 완료 시 자동 취소선 표시 및 되돌리기가 동작. 테스트 전체 통과.

---

## Phase 4: User Story 2 - 긴 휴식 시작 시 완료 작업 삭제 및 요약 모달 (Priority: P1)

**Goal**: 긴 휴식 전환 시 취소선 작업을 자동 삭제하고 완료 요약 모달을 표시한다.

**Independent Test**: 취소선 작업이 있는 상태에서 긴 휴식 전환 시 삭제되고 모달에 작업 목록이 표시되는지 확인.

### Tests for User Story 2 ⚠️

> **NOTE: 테스트를 먼저 작성하고, 실패를 확인한 후 구현 진행**

- [x] T019 [P] [US2] TaskService.deleteStrikethroughTasks() 단위 테스트 작성 — 취소선 작업만 삭제, 수동 완료 작업 유지 in src/test/kotlin/com/example/speckittest/service/TaskServiceTest.kt
- [x] T020 [P] [US2] PomodoroSessionService.completeSession() 긴 휴식 전환 시 삭제 + 요약 응답 테스트 작성 in src/test/kotlin/com/example/speckittest/service/PomodoroSessionServiceTest.kt

### Implementation for User Story 2

- [x] T021 [US2] TaskService에 deleteStrikethroughTasks() 메서드 구현 — 취소선 작업 삭제 후 삭제된 작업 목록 반환 in src/main/kotlin/com/example/speckittest/service/TaskService.kt
- [x] T022 [US2] PomodoroSessionService.completeSession()에서 긴 휴식 전환 시 TaskService.deleteStrikethroughTasks() 호출 및 completedTasksSummary 응답에 포함 in src/main/kotlin/com/example/speckittest/service/PomodoroSessionService.kt
- [x] T023 [US2] index.html에 완료 작업 요약 모달 HTML 구조 추가 (오버레이 + 모달 박스 + 작업 목록 + 닫기 버튼) in src/main/resources/templates/index.html
- [x] T024 [US2] 모달 CSS 스타일 추가 (오버레이, 중앙 정렬, 애니메이션) in src/main/resources/static/css/style.css
- [x] T025 [US2] timer.js에서 세션 완료 응답의 completedTasksSummary 처리 — 모달 렌더링 및 표시 in src/main/resources/static/js/timer.js
- [x] T026 [US2] timer.js에서 모달 닫기 처리 (닫기 버튼 클릭, 외부 영역 클릭) in src/main/resources/static/js/timer.js
- [x] T027 [US2] timer.js에서 작업 삭제 후 작업 목록 UI 갱신 및 작업 개수 업데이트 in src/main/resources/static/js/timer.js

**Checkpoint**: 긴 휴식 전환 시 취소선 작업 삭제, 모달 표시, 닫기 동작 완료. 테스트 전체 통과.

---

## Phase 5: Polish & Cross-Cutting Concerns

**Purpose**: 전체 기능 통합 검증 및 품질 향상

- [x] T028 [P] 취소선/삭제 이벤트에 대한 구조화된 로깅 추가 in src/main/kotlin/com/example/speckittest/service/TaskService.kt
- [x] T029 전체 빌드 및 테스트 통과 확인 (./gradlew clean build)
- [ ] T030 quickstart.md 시나리오에 따른 수동 검증 수행

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: 즉시 시작 가능 — 기존 코드에 필드 추가
- **Foundational (Phase 2)**: Phase 1 완료 후 시작 — DTO 생성
- **User Story 1 (Phase 3)**: Phase 2 완료 후 시작 — 취소선 기능
- **User Story 2 (Phase 4)**: Phase 3 완료 후 시작 — US1의 취소선이 있어야 삭제/모달 동작
- **Polish (Phase 5)**: Phase 4 완료 후 시작

### User Story Dependencies

- **User Story 1 (P1)**: Phase 2 완료 후 시작 가능. 다른 스토리 의존성 없음.
- **User Story 2 (P1)**: User Story 1에 의존 — 취소선이 적용된 작업이 있어야 삭제 및 모달 기능이 의미를 가짐.

### Within Each User Story

- 테스트를 먼저 작성하고 실패 확인 (Red)
- Repository → Service → Controller 순서
- 서버 구현 → 클라이언트 UI 순서
- 스토리 완료 후 다음 스토리로 이동

### Parallel Opportunities

- T005, T006: 공통 DTO 병렬 생성
- T007, T008, T009, T010: US1 테스트 병렬 작성
- T019, T020: US2 테스트 병렬 작성

---

## Parallel Example: User Story 1

```bash
# US1 테스트 병렬 작성:
Task: "T007 TaskService.strikethroughNextTask() 단위 테스트"
Task: "T008 TaskService.toggleStrikethrough() 단위 테스트"
Task: "T009 PomodoroSessionService.completeSession() 취소선 연동 테스트"
Task: "T010 PATCH /api/v1/tasks/{id}/strikethrough API 통합 테스트"
```

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Phase 1 완료: Task 엔티티 + DTO 변경
2. Phase 2 완료: 공통 DTO 생성
3. Phase 3 완료: 뽀모도로 완료 → 자동 취소선
4. **중단 후 검증**: 취소선 표시/되돌리기 독립 테스트
5. MVP 배포 가능

### Incremental Delivery

1. Setup + Foundational → 기반 준비
2. User Story 1 → 자동 취소선 (MVP!)
3. User Story 2 → 자동 삭제 + 모달 (완성)
4. Polish → 로깅, 최종 검증

---

## Notes

- 헌법 원칙 I (테스트 우선 개발)에 따라 모든 기능에 테스트 포함
- [P] 태스크 = 다른 파일, 의존성 없음
- [Story] 라벨로 사용자 스토리별 추적 가능
- 각 사용자 스토리는 체크포인트에서 독립적으로 검증 가능
- 태스크 완료마다 커밋
