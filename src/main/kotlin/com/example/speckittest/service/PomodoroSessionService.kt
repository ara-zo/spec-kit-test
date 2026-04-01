package com.example.speckittest.service

import com.example.speckittest.domain.PomodoroSession
import com.example.speckittest.domain.SessionHistory
import com.example.speckittest.domain.SessionStatus
import com.example.speckittest.domain.TimerMode
import com.example.speckittest.dto.NotificationInfo
import com.example.speckittest.dto.SessionResponse
import com.example.speckittest.dto.SessionTransitionResponse
import com.example.speckittest.repository.PomodoroSessionRepository
import com.example.speckittest.repository.SessionHistoryRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
@Transactional
class PomodoroSessionService(
    private val sessionRepository: PomodoroSessionRepository,
    private val historyRepository: SessionHistoryRepository,
    private val settingsService: SettingsService,
    private val taskService: TaskService
) {

    private val log = LoggerFactory.getLogger(javaClass)

    private fun getSession(): PomodoroSession =
        sessionRepository.findById(1L)
            .orElseThrow { NoSuchElementException("세션을 찾을 수 없습니다") }

    fun getCurrentSession(): SessionResponse {
        val session = getSession()
        val settings = settingsService.getSettings()
        return toResponse(session, settings.autoStartBreak, settings.autoStartPomodoro)
    }

    fun startSession(): SessionResponse {
        val session = getSession()
        check(session.status != SessionStatus.RUNNING) { "이미 실행 중인 세션입니다" }

        session.status = SessionStatus.RUNNING
        sessionRepository.save(session)

        log.info("세션 시작: mode={}, remainingSeconds={}", session.currentMode, session.remainingSeconds)

        val settings = settingsService.getSettings()
        return toResponse(session, settings.autoStartBreak, settings.autoStartPomodoro)
    }

    fun pauseSession(): SessionResponse {
        val session = getSession()
        check(session.status == SessionStatus.RUNNING) { "실행 중인 세션만 일시정지할 수 있습니다" }

        session.status = SessionStatus.PAUSED
        sessionRepository.save(session)

        log.info("세션 일시정지: mode={}, remainingSeconds={}", session.currentMode, session.remainingSeconds)

        val settings = settingsService.getSettings()
        return toResponse(session, settings.autoStartBreak, settings.autoStartPomodoro)
    }

    fun syncRemainingSeconds(remainingSeconds: Int): SessionResponse {
        val session = getSession()
        session.remainingSeconds = remainingSeconds.coerceAtLeast(0)
        sessionRepository.save(session)

        val settings = settingsService.getSettings()
        return toResponse(session, settings.autoStartBreak, settings.autoStartPomodoro)
    }

    fun completeSession(): SessionTransitionResponse {
        val session = getSession()
        val settings = settingsService.getSettings()
        val previousMode = session.currentMode

        // 세션 이력 저장
        val durationMinutes = when (previousMode) {
            TimerMode.POMODORO -> settings.pomodoroMinutes
            TimerMode.SHORT_BREAK -> settings.shortBreakMinutes
            TimerMode.LONG_BREAK -> settings.longBreakMinutes
        }
        historyRepository.save(
            SessionHistory(
                mode = previousMode,
                durationMinutes = durationMinutes,
                startedAt = LocalDateTime.now().minusMinutes(durationMinutes.toLong()),
                completedAt = LocalDateTime.now()
            )
        )

        // 카운터 증가
        when (previousMode) {
            TimerMode.POMODORO -> {
                session.pomodoroCount++
                session.currentCyclePosition++
            }
            TimerMode.SHORT_BREAK -> session.shortBreakCount++
            TimerMode.LONG_BREAK -> {
                session.longBreakCount++
                session.currentCyclePosition = 0
            }
        }

        // 다음 모드 결정
        val nextMode = when (previousMode) {
            TimerMode.POMODORO -> {
                if (session.currentCyclePosition >= settings.longBreakInterval) {
                    TimerMode.LONG_BREAK
                } else {
                    TimerMode.SHORT_BREAK
                }
            }
            TimerMode.SHORT_BREAK -> TimerMode.POMODORO
            TimerMode.LONG_BREAK -> TimerMode.POMODORO
        }

        val nextSeconds = when (nextMode) {
            TimerMode.POMODORO -> settings.pomodoroMinutes * 60
            TimerMode.SHORT_BREAK -> settings.shortBreakMinutes * 60
            TimerMode.LONG_BREAK -> settings.longBreakMinutes * 60
        }

        session.currentMode = nextMode
        session.remainingSeconds = nextSeconds
        session.status = SessionStatus.IDLE
        sessionRepository.save(session)

        val notificationMessage = when (previousMode) {
            TimerMode.POMODORO -> "뽀모도로 완료! ${if (nextMode == TimerMode.LONG_BREAK) "긴 휴식" else "짧은 휴식"}을 시작합니다"
            TimerMode.SHORT_BREAK -> "휴식 완료! 뽀모도로를 시작합니다"
            TimerMode.LONG_BREAK -> "긴 휴식 완료! 뽀모도로를 시작합니다"
        }

        // 뽀모도로 완료 시 작업 취소선 적용
        val strikethroughTask = if (previousMode == TimerMode.POMODORO) {
            taskService.strikethroughNextTask()
        } else null

        // 긴 휴식 전환 시 취소선 작업 자동 삭제 및 요약 생성
        val completedTasksSummary = if (nextMode == TimerMode.LONG_BREAK) {
            taskService.deleteStrikethroughTasks(session.pomodoroCount)
        } else null

        log.info("세션 완료: {} → {}, pomodoroCount={}, cyclePosition={}",
            previousMode, nextMode, session.pomodoroCount, session.currentCyclePosition)

        return SessionTransitionResponse(
            currentMode = session.currentMode.name,
            remainingSeconds = session.remainingSeconds,
            status = session.status.name,
            pomodoroCount = session.pomodoroCount,
            shortBreakCount = session.shortBreakCount,
            longBreakCount = session.longBreakCount,
            currentCyclePosition = session.currentCyclePosition,
            totalSeconds = nextSeconds,
            autoStartBreak = settings.autoStartBreak,
            autoStartPomodoro = settings.autoStartPomodoro,
            notification = NotificationInfo(
                message = notificationMessage,
                previousMode = previousMode.name,
                nextMode = nextMode.name
            ),
            strikethroughTask = strikethroughTask,
            completedTasksSummary = completedTasksSummary
        )
    }

    fun resetSession(): SessionResponse {
        val session = getSession()
        val settings = settingsService.getSettings()

        session.currentMode = TimerMode.POMODORO
        session.remainingSeconds = settings.pomodoroMinutes * 60
        session.status = SessionStatus.IDLE
        session.pomodoroCount = 0
        session.shortBreakCount = 0
        session.longBreakCount = 0
        session.currentCyclePosition = 0
        sessionRepository.save(session)

        log.info("세션 재시작: 모든 카운터 초기화")

        return toResponse(session, settings.autoStartBreak, settings.autoStartPomodoro)
    }

    private fun toResponse(session: PomodoroSession, autoStartBreak: Boolean, autoStartPomodoro: Boolean): SessionResponse {
        val settings = settingsService.getSettings()
        val totalSeconds = when (session.currentMode) {
            TimerMode.POMODORO -> settings.pomodoroMinutes * 60
            TimerMode.SHORT_BREAK -> settings.shortBreakMinutes * 60
            TimerMode.LONG_BREAK -> settings.longBreakMinutes * 60
        }
        return SessionResponse(
            currentMode = session.currentMode.name,
            remainingSeconds = session.remainingSeconds,
            status = session.status.name,
            pomodoroCount = session.pomodoroCount,
            shortBreakCount = session.shortBreakCount,
            longBreakCount = session.longBreakCount,
            currentCyclePosition = session.currentCyclePosition,
            totalSeconds = totalSeconds,
            autoStartBreak = autoStartBreak,
            autoStartPomodoro = autoStartPomodoro
        )
    }
}
