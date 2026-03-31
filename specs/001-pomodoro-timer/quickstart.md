# 퀵스타트: 뽀모도로 타이머 웹서비스

**Branch**: `001-pomodoro-timer` | **Date**: 2026-03-31

## 사전 요구사항

- JDK 17 이상
- Docker & Docker Compose (컨테이너 실행 시)

## 로컬 실행

```bash
# 1. 의존성 설치 및 빌드
./gradlew build

# 2. 애플리케이션 실행
./gradlew bootRun

# 3. 브라우저에서 접속
open http://localhost:8080
```

## Docker 실행

```bash
# 1. 이미지 빌드 및 실행
docker-compose up --build

# 2. 브라우저에서 접속
open http://localhost:8080
```

## 테스트

```bash
# 전체 테스트 실행
./gradlew test

# 특정 테스트 클래스 실행
./gradlew test --tests "com.example.speckittest.service.PomodoroSessionServiceTest"
```

## 기본 사용법

1. `http://localhost:8080` 접속
2. **START** 버튼을 클릭하여 25분 뽀모도로 시작
3. 타이머가 완료되면 자동으로 5분 짧은 휴식으로 전환
4. 우측 패널에서 "**+ Add another task**"로 작업 추가
5. 설정 패널에서 시간/자동 시작 등 커스터마이징

## 주요 엔드포인트

| 경로 | 설명 |
|------|------|
| `GET /` | 메인 페이지 |
| `GET /api/v1/sessions/current` | 현재 세션 상태 |
| `GET /api/v1/tasks` | 작업 목록 |
| `GET /api/v1/settings` | 현재 설정 |
| `GET /actuator/health` | 헬스체크 |

## H2 콘솔

개발 환경에서 H2 콘솔을 통해 데이터베이스를 직접 확인할 수 있다.

- URL: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:pomodoro`
- Username: `sa`
- Password: (비어있음)
