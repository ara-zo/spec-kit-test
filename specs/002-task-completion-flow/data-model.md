# 데이터 모델: 뽀모도로 작업 완료 플로우

**Branch**: `002-task-completion-flow` | **Date**: 2026-04-01

## 엔티티 변경

### 1. Task (작업) — 수정

기존 Task 엔티티에 자동 취소선 상태를 나타내는 `strikethrough` 필드를 추가한다.

| 필드 | 타입 | 제약조건 | 설명 | 변경 |
|------|------|----------|------|------|
| id | Long | PK, auto-generated | 고유 식별자 | 기존 |
| name | VARCHAR(255) | NOT NULL | 작업명 | 기존 |
| completed | BOOLEAN | NOT NULL, DEFAULT false | 수동 완료 여부 (체크박스) | 기존 |
| **strikethrough** | **BOOLEAN** | **NOT NULL, DEFAULT false** | **자동 취소선 여부 (뽀모도로 완료에 의한)** | **추가** |
| display_order | INT | NOT NULL | 표시 순서 | 기존 |
| created_at | TIMESTAMP | NOT NULL | 생성 시각 | 기존 |

**상태 규칙**:
- `completed`와 `strikethrough`는 독립적으로 관리된다
- `strikethrough=true`: 뽀모도로 세션 완료 시 자동 적용, 사용자가 클릭하여 해제 가능
- `completed=true`: 사용자가 체크박스를 클릭하여 수동 완료
- 긴 휴식 시작 시 `strikethrough=true`인 작업만 자동 삭제 대상

**취소선 적용 규칙**:
- 대상: `strikethrough=false AND completed=false`인 작업 중 `display_order`가 가장 작은 것
- 시점: 뽀모도로 세션 완료 → 짧은 휴식 또는 긴 휴식 전환 시
- 뽀모도로 1세션 = 1개 작업에 취소선 적용

**자동 삭제 규칙**:
- 대상: `strikethrough=true`인 모든 작업
- 시점: 긴 휴식 시작 시에만 발생
- 삭제 전 대상 작업 목록을 응답에 포함 (모달 표시용)

---

### 2. 신규 DTO — CompletedTasksSummary

세션 완료 API 응답에 포함되는 완료 작업 요약 정보.

| 필드 | 타입 | 설명 |
|------|------|------|
| deletedTasks | List<DeletedTaskInfo> | 삭제된 작업 목록 (이름, 순서) |
| totalCompleted | Int | 삭제된 작업 총 수 |
| pomodoroCount | Int | 해당 사이클의 뽀모도로 완료 횟수 |

**DeletedTaskInfo**:

| 필드 | 타입 | 설명 |
|------|------|------|
| name | String | 작업명 |
| displayOrder | Int | 완료 순서 |

---

### 3. SessionTransitionResponse — 수정

기존 세션 전환 응답에 다음 필드를 추가한다.

| 필드 | 타입 | 설명 | 변경 |
|------|------|------|------|
| strikethroughTask | TaskResponse? | 취소선이 적용된 작업 (짧은 휴식/긴 휴식 전환 시) | 추가 |
| completedTasksSummary | CompletedTasksSummary? | 완료 작업 요약 (긴 휴식 전환 시에만) | 추가 |

## 엔티티 관계

```
Settings (1) ──── 독립
PomodoroSession (1) ──── 독립
SessionHistory (N) ──── 독립
Task (N) ──── 독립 (세션 완료 이벤트에 의해 strikethrough 상태 변경)
```

기존과 동일하게 엔티티 간 직접 참조 관계는 없다. `PomodoroSessionService`가 `TaskService`를 호출하여 세션 완료 시 작업 상태를 변경한다 (서비스 계층에서의 연동).

## 스키마 변경

```sql
-- task 테이블에 strikethrough 컬럼 추가
ALTER TABLE task ADD COLUMN strikethrough BOOLEAN NOT NULL DEFAULT false;
```

기존 `schema.sql`의 task 테이블 CREATE 문에 `strikethrough` 컬럼을 추가한다.