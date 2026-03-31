# REST API 계약: 뽀모도로 타이머 웹서비스

**Branch**: `001-pomodoro-timer` | **Date**: 2026-03-31
**Base URL**: `/api/v1`

## 공통 규칙

- 모든 요청/응답 본문은 `application/json` 형식
- 에러 응답 구조:

```json
{
  "code": "VALIDATION_ERROR",
  "message": "설명 메시지",
  "details": ["구체적 오류 내용"]
}
```

- HTTP 상태 코드:
  - `200` 성공 (조회/수정)
  - `201` 생성 성공
  - `204` 삭제 성공 (본문 없음)
  - `400` 유효성 검증 실패
  - `404` 리소스 없음
  - `500` 서버 내부 오류

---

## 1. 페이지 라우트 (Thymeleaf)

| 메서드 | 경로 | 설명 |
|--------|------|------|
| GET | `/` | 메인 페이지 (타이머 + 작업 패널 + 설정) |

---

## 2. 세션 API (`/api/v1/sessions`)

### GET /api/v1/sessions/current

현재 세션 상태를 조회한다.

**응답 200**:

```json
{
  "currentMode": "POMODORO",
  "remainingSeconds": 1500,
  "status": "IDLE",
  "pomodoroCount": 0,
  "shortBreakCount": 0,
  "longBreakCount": 0,
  "currentCyclePosition": 0,
  "totalSeconds": 1500,
  "autoStartBreak": false,
  "autoStartPomodoro": false
}
```

### POST /api/v1/sessions/start

타이머를 시작한다 (IDLE/PAUSED → RUNNING).

**응답 200**: 현재 세션 상태 (위와 동일한 구조)

**응답 400**: 이미 RUNNING 상태인 경우

### POST /api/v1/sessions/pause

타이머를 일시정지한다 (RUNNING → PAUSED).

**응답 200**: 현재 세션 상태

**응답 400**: RUNNING 상태가 아닌 경우

### POST /api/v1/sessions/complete

현재 세션을 완료하고 다음 모드로 전환한다. 클라이언트에서 타이머가 00:00에 도달했을 때 호출한다.

**응답 200**:

```json
{
  "currentMode": "SHORT_BREAK",
  "remainingSeconds": 300,
  "status": "IDLE",
  "pomodoroCount": 1,
  "shortBreakCount": 0,
  "longBreakCount": 0,
  "currentCyclePosition": 1,
  "totalSeconds": 300,
  "autoStartBreak": false,
  "autoStartPomodoro": false,
  "notification": {
    "message": "뽀모도로 완료! 짧은 휴식을 시작합니다",
    "previousMode": "POMODORO",
    "nextMode": "SHORT_BREAK"
  }
}
```

### POST /api/v1/sessions/reset

모든 카운터를 초기화하고 기본 뽀모도로 모드로 복귀한다.

**응답 200**: 초기화된 세션 상태

### POST /api/v1/sessions/sync

클라이언트의 남은 시간을 서버에 동기화한다. 주기적으로(예: 10초마다) 호출하여 세션 상태를 보존한다.

**요청 본문**:

```json
{
  "remainingSeconds": 1234
}
```

**응답 200**: 현재 세션 상태

---

## 3. 작업 API (`/api/v1/tasks`)

### GET /api/v1/tasks

모든 작업 목록을 조회한다 (display_order 순).

**응답 200**:

```json
[
  {
    "id": 1,
    "name": "보고서 작성",
    "completed": false,
    "displayOrder": 1
  },
  {
    "id": 2,
    "name": "이메일 확인",
    "completed": true,
    "displayOrder": 2
  }
]
```

### POST /api/v1/tasks

새 작업을 추가한다.

**요청 본문**:

```json
{
  "name": "새 작업"
}
```

**응답 201**: 생성된 작업 객체

**응답 400**: name이 비어있거나 255자 초과

### PATCH /api/v1/tasks/{id}/toggle

작업의 완료 상태를 토글한다 (완료 ↔ 미완료).

**응답 200**: 업데이트된 작업 객체

**응답 404**: 해당 id의 작업이 없는 경우

### DELETE /api/v1/tasks/{id}

작업을 삭제한다.

**응답 204**: 본문 없음

**응답 404**: 해당 id의 작업이 없는 경우

### DELETE /api/v1/tasks/completed

완료된 모든 작업을 일괄 삭제한다.

**응답 204**: 본문 없음

---

## 4. 설정 API (`/api/v1/settings`)

### GET /api/v1/settings

현재 설정을 조회한다.

**응답 200**:

```json
{
  "pomodoroMinutes": 25,
  "shortBreakMinutes": 5,
  "longBreakMinutes": 15,
  "longBreakInterval": 4,
  "autoStartBreak": false,
  "autoStartPomodoro": false
}
```

### PUT /api/v1/settings

설정을 전체 업데이트한다.

**요청 본문**:

```json
{
  "pomodoroMinutes": 30,
  "shortBreakMinutes": 10,
  "longBreakMinutes": 20,
  "longBreakInterval": 6,
  "autoStartBreak": true,
  "autoStartPomodoro": false
}
```

**응답 200**: 업데이트된 설정 객체

**응답 400**: 유효성 검증 실패 (시간: 1~120분, 간격: 1~10)
