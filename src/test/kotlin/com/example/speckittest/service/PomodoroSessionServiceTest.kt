package com.example.speckittest.service

import com.example.speckittest.domain.SessionStatus
import com.example.speckittest.domain.TimerMode
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.transaction.annotation.Transactional
import kotlin.test.assertEquals

@SpringBootTest
@Transactional
class PomodoroSessionServiceTest {

    @Autowired
    lateinit var service: PomodoroSessionService

    @Test
    fun `현재 세션을 조회할 수 있다`() {
        val response = service.getCurrentSession()
        assertEquals(TimerMode.POMODORO.name, response.currentMode)
        assertEquals(1500, response.remainingSeconds)
        assertEquals(SessionStatus.IDLE.name, response.status)
    }

    @Test
    fun `IDLE 상태에서 시작할 수 있다`() {
        val response = service.startSession()
        assertEquals(SessionStatus.RUNNING.name, response.status)
    }

    @Test
    fun `RUNNING 상태에서 일시정지할 수 있다`() {
        service.startSession()
        val response = service.pauseSession()
        assertEquals(SessionStatus.PAUSED.name, response.status)
    }

    @Test
    fun `PAUSED 상태에서 재개할 수 있다`() {
        service.startSession()
        service.pauseSession()
        val response = service.startSession()
        assertEquals(SessionStatus.RUNNING.name, response.status)
    }

    @Test
    fun `이미 RUNNING 상태에서 시작하면 예외가 발생한다`() {
        service.startSession()
        assertThrows<IllegalStateException> {
            service.startSession()
        }
    }

    @Test
    fun `RUNNING 상태가 아닌데 일시정지하면 예외가 발생한다`() {
        assertThrows<IllegalStateException> {
            service.pauseSession()
        }
    }

    @Test
    fun `남은 시간을 동기화할 수 있다`() {
        service.startSession()
        val response = service.syncRemainingSeconds(1234)
        assertEquals(1234, response.remainingSeconds)
    }

    // === US2: 세션 전환 테스트 ===

    @Test
    fun `뽀모도로 완료 시 짧은 휴식으로 전환된다`() {
        val response = service.completeSession()
        assertEquals("SHORT_BREAK", response.currentMode)
        assertEquals(300, response.remainingSeconds)
        assertEquals(1, response.pomodoroCount)
        assertEquals("IDLE", response.status)
        assertEquals("뽀모도로 완료! 짧은 휴식을 시작합니다", response.notification?.message)
    }

    @Test
    fun `짧은 휴식 완료 시 뽀모도로로 전환된다`() {
        service.completeSession() // POMODORO → SHORT_BREAK
        val response = service.completeSession() // SHORT_BREAK → POMODORO
        assertEquals("POMODORO", response.currentMode)
        assertEquals(1500, response.remainingSeconds)
        assertEquals("휴식 완료! 뽀모도로를 시작합니다", response.notification?.message)
    }

    @Test
    fun `4번째 뽀모도로 완료 후 긴 휴식으로 전환된다`() {
        // 4사이클: P→SB→P→SB→P→SB→P→LB
        repeat(3) {
            service.completeSession() // POMODORO → SHORT_BREAK
            service.completeSession() // SHORT_BREAK → POMODORO
        }
        val response = service.completeSession() // 4번째 POMODORO → LONG_BREAK
        assertEquals("LONG_BREAK", response.currentMode)
        assertEquals(900, response.remainingSeconds)
        assertEquals(4, response.pomodoroCount)
    }

    @Test
    fun `세션 재시작으로 모든 카운터가 초기화된다`() {
        service.completeSession() // 뽀모도로 1회 완료
        val response = service.resetSession()
        assertEquals("POMODORO", response.currentMode)
        assertEquals(1500, response.remainingSeconds)
        assertEquals("IDLE", response.status)
        assertEquals(0, response.pomodoroCount)
        assertEquals(0, response.shortBreakCount)
        assertEquals(0, response.longBreakCount)
    }
}
