# 퀵스타트: 뽀모도로 작업 완료 플로우

**Branch**: `002-task-completion-flow` | **Date**: 2026-04-01

## 사전 요구사항

- 001-pomodoro-timer 기능이 구현 완료된 상태
- JDK 17 이상

## 로컬 실행

```bash
# 1. 빌드
./gradlew build

# 2. 실행
./gradlew bootRun

# 3. 브라우저 접속
open http://localhost:8080
```

## 기능 확인 방법

### 자동 취소선 테스트

1. `http://localhost:8080` 접속
2. 우측 패널에서 작업 3개 추가 (예: "보고서 작성", "이메일 확인", "코드 리뷰")
3. **START** 버튼으로 뽀모도로 시작 (테스트 시 설정에서 시간을 1분으로 단축 권장)
4. 타이머 완료 후 짧은 휴식으로 전환 시 첫 번째 작업에 취소선이 표시되는지 확인
5. 취소선이 표시된 작업을 클릭하여 취소선 해제 가능 여부 확인

### 완료 작업 삭제 + 모달 테스트

1. 설정에서 긴 휴식 간격을 2로 변경 (빠른 테스트)
2. 뽀모도로 2회 완료 (각 완료 시 작업에 취소선 확인)
3. 긴 휴식 전환 시:
   - 취소선 작업이 자동 삭제되는지 확인
   - 완료 작업 요약 모달이 표시되는지 확인
   - 모달에 삭제된 작업명과 뽀모도로 수 요약이 표시되는지 확인
4. 모달 닫기 (닫기 버튼 또는 외부 클릭) 후 긴 휴식 타이머 진행 확인

## 주요 변경 엔드포인트

| 경로 | 변경 내용 |
|------|-----------|
| `POST /api/v1/sessions/complete` | 응답에 `strikethroughTask`, `completedTasksSummary` 추가 |
| `PATCH /api/v1/tasks/{id}/strikethrough` | 신규 — 취소선 토글 API |
| `GET /api/v1/tasks` | 응답에 `strikethrough` 필드 추가 |

## 테스트

```bash
# 전체 테스트 실행
./gradlew test

# 작업 서비스 테스트
./gradlew test --tests "com.example.speckittest.service.TaskServiceTest"

# 세션 서비스 테스트
./gradlew test --tests "com.example.speckittest.service.PomodoroSessionServiceTest"
```
