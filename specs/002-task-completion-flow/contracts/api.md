# REST API 계약: 뽀모도로 작업 완료 플로우

**Branch**: `002-task-completion-flow` | **Date**: 2026-04-01
**Base URL**: `/api/v1`

## 변경 API

### POST /api/v1/sessions/complete (수정)

기존 세션 완료 응답에 취소선 적용 작업 정보와 완료 작업 요약을 추가한다.

**응답 200 — 짧은 휴식으로 전환 시** (기존 필드 + 신규 필드):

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
  },
  "strikethroughTask": {
    "id": 1,
    "name": "보고서 작성",
    "completed": false,
    "strikethrough": true,
    "displayOrder": 1
  },
  "completedTasksSummary": null
}
```

**응답 200 — 긴 휴식으로 전환 시** (취소선 적용 + 자동 삭제 + 요약):

```json
{
  "currentMode": "LONG_BREAK",
  "remainingSeconds": 900,
  "status": "IDLE",
  "pomodoroCount": 4,
  "shortBreakCount": 3,
  "longBreakCount": 0,
  "currentCyclePosition": 4,
  "totalSeconds": 900,
  "autoStartBreak": false,
  "autoStartPomodoro": false,
  "notification": {
    "message": "뽀모도로 완료! 긴 휴식을 시작합니다",
    "previousMode": "POMODORO",
    "nextMode": "LONG_BREAK"
  },
  "strikethroughTask": {
    "id": 4,
    "name": "코드 리뷰",
    "completed": false,
    "strikethrough": true,
    "displayOrder": 4
  },
  "completedTasksSummary": {
    "deletedTasks": [
      { "name": "보고서 작성", "displayOrder": 1 },
      { "name": "이메일 확인", "displayOrder": 2 },
      { "name": "회의 준비", "displayOrder": 3 },
      { "name": "코드 리뷰", "displayOrder": 4 }
    ],
    "totalCompleted": 4,
    "pomodoroCount": 4
  }
}
```

**응답 200 — 취소선 대상 작업이 없을 때**:

```json
{
  "...기존 필드 동일...",
  "strikethroughTask": null,
  "completedTasksSummary": null
}
```

**참고**: `strikethroughTask`는 뽀모도로 완료 시에만 값이 존재하며, 휴식 완료 시에는 항상 `null`이다. `completedTasksSummary`는 긴 휴식 전환 시에만 값이 존재한다.

---

## 신규 API

### PATCH /api/v1/tasks/{id}/strikethrough

작업의 자동 취소선 상태를 토글한다 (취소선 표시 ↔ 해제).

**응답 200**:

```json
{
  "id": 1,
  "name": "보고서 작성",
  "completed": false,
  "strikethrough": false,
  "displayOrder": 1
}
```

**응답 404**: 해당 id의 작업이 없는 경우

---

## 기존 API 응답 변경

### GET /api/v1/tasks (수정)

작업 목록 응답에 `strikethrough` 필드가 추가된다.

**응답 200**:

```json
[
  {
    "id": 1,
    "name": "보고서 작성",
    "completed": false,
    "strikethrough": true,
    "displayOrder": 1
  },
  {
    "id": 2,
    "name": "이메일 확인",
    "completed": true,
    "strikethrough": false,
    "displayOrder": 2
  }
]
```

### POST /api/v1/tasks (수정)

새 작업 생성 응답에 `strikethrough` 필드가 추가된다 (항상 `false`).

### PATCH /api/v1/tasks/{id}/toggle (수정)

토글 응답에 `strikethrough` 필드가 추가된다.

### DELETE /api/v1/tasks/completed (기존 유지)

수동 완료 작업(`completed=true`) 일괄 삭제는 기존과 동일하게 동작한다.
