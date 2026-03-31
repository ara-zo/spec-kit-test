# 데이터 모델: 뽀모도로 타이머 웹서비스

**Branch**: `001-pomodoro-timer` | **Date**: 2026-03-31

## 엔티티

### 1. PomodoroSession (뽀모도로 세션)

현재 진행 중인 타이머 세션의 상태를 관리한다. 단일 사용자이므로 항상 1개의 레코드만 존재한다.

| 필드 | 타입 | 제약조건 | 설명 |
|------|------|----------|------|
| id | Long | PK, auto-generated | 고유 식별자 |
| current_mode | VARCHAR(20) | NOT NULL | 현재 타이머 모드 (POMODORO, SHORT_BREAK, LONG_BREAK) |
| remaining_seconds | INT | NOT NULL, >= 0 | 남은 시간 (초) |
| status | VARCHAR(20) | NOT NULL | 세션 상태 (IDLE, RUNNING, PAUSED) |
| pomodoro_count | INT | NOT NULL, DEFAULT 0 | 뽀모도로 완료 횟수 |
| short_break_count | INT | NOT NULL, DEFAULT 0 | 짧은 휴식 완료 횟수 |
| long_break_count | INT | NOT NULL, DEFAULT 0 | 긴 휴식 완료 횟수 |
| current_cycle_position | INT | NOT NULL, DEFAULT 0 | 현재 사이클 내 뽀모도로 진행 횟수 (긴 휴식 간격 추적용) |

**상태 전이 다이어그램**:

```
IDLE --[START]--> RUNNING --[STOP]--> PAUSED
                     |                   |
                     |               [START]
                     |                   |
                     v                   v
               [타이머 완료]         RUNNING
                     |
                     v
              다음 모드로 전환
              (IDLE 상태로 시작)
```

**모드 전환 규칙**:
- POMODORO 완료 → current_cycle_position < long_break_interval ? SHORT_BREAK : LONG_BREAK
- SHORT_BREAK 완료 → POMODORO
- LONG_BREAK 완료 → POMODORO (current_cycle_position 초기화)

---

### 2. SessionHistory (세션 이력)

완료된 세션의 기록을 축적한다. 조회 UI는 초기 스코프 외.

| 필드 | 타입 | 제약조건 | 설명 |
|------|------|----------|------|
| id | Long | PK, auto-generated | 고유 식별자 |
| mode | VARCHAR(20) | NOT NULL | 세션 모드 (POMODORO, SHORT_BREAK, LONG_BREAK) |
| duration_minutes | INT | NOT NULL | 설정된 시간 (분) |
| started_at | TIMESTAMP | NOT NULL | 세션 시작 시각 |
| completed_at | TIMESTAMP | NOT NULL | 세션 완료 시각 |

**인덱스**: `idx_session_history_completed_at` on `completed_at` (향후 이력 조회 시 시간순 정렬 최적화)

---

### 3. Task (작업)

사용자가 관리하는 할 일 항목.

| 필드 | 타입 | 제약조건 | 설명 |
|------|------|----------|------|
| id | Long | PK, auto-generated | 고유 식별자 |
| name | VARCHAR(255) | NOT NULL | 작업명 |
| completed | BOOLEAN | NOT NULL, DEFAULT false | 완료 여부 |
| display_order | INT | NOT NULL | 표시 순서 |
| created_at | TIMESTAMP | NOT NULL | 생성 시각 |

**인덱스**: `idx_task_display_order` on `display_order` (목록 정렬 최적화)

**유효성 검증**:
- name: 빈 문자열 불가, 최대 255자
- display_order: 새 작업 추가 시 기존 최대값 + 1

---

### 4. Settings (설정)

사용자의 타이머 설정. 단일 사용자이므로 항상 1개의 레코드만 존재한다 (id=1 고정).

| 필드 | 타입 | 제약조건 | 설명 |
|------|------|----------|------|
| id | Long | PK, DEFAULT 1 | 고유 식별자 (항상 1) |
| pomodoro_minutes | INT | NOT NULL, DEFAULT 25 | 뽀모도로 시간 (분) |
| short_break_minutes | INT | NOT NULL, DEFAULT 5 | 짧은 휴식 시간 (분) |
| long_break_minutes | INT | NOT NULL, DEFAULT 15 | 긴 휴식 시간 (분) |
| long_break_interval | INT | NOT NULL, DEFAULT 4 | 긴 휴식 전 뽀모도로 횟수 |
| auto_start_break | BOOLEAN | NOT NULL, DEFAULT false | 휴식 자동 시작 여부 |
| auto_start_pomodoro | BOOLEAN | NOT NULL, DEFAULT false | 뽀모도로 자동 시작 여부 |

**유효성 검증**:
- 시간 필드 (pomodoro_minutes, short_break_minutes, long_break_minutes): 최소 1, 최대 120
- long_break_interval: 최소 1, 최대 10

## 엔티티 관계

```
Settings (1) ──── 독립 (세션과 직접 참조 없음, 서비스 계층에서 조회)
PomodoroSession (1) ──── 독립 (단일 레코드)
SessionHistory (N) ──── 독립 (세션 완료 시 새 레코드 생성)
Task (N) ──── 독립 (세션과 무관하게 관리)
```

모든 엔티티는 독립적으로 관리된다. 단일 사용자 서비스이므로 사용자 외래키가 불필요하며, 엔티티 간 직접 참조 관계가 없다. 서비스 계층에서 필요 시 Settings를 조회하여 세션 전환에 반영한다.
