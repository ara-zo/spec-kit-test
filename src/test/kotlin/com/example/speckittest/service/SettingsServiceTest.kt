package com.example.speckittest.service

import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.transaction.annotation.Transactional
import kotlin.test.assertEquals

@SpringBootTest
@Transactional
class SettingsServiceTest {

    @Autowired
    lateinit var service: SettingsService

    @Test
    fun `기본 설정을 조회할 수 있다`() {
        val settings = service.getSettingsResponse()
        assertEquals(25, settings.pomodoroMinutes)
        assertEquals(5, settings.shortBreakMinutes)
        assertEquals(15, settings.longBreakMinutes)
        assertEquals(4, settings.longBreakInterval)
        assertEquals(false, settings.autoStartBreak)
        assertEquals(false, settings.autoStartPomodoro)
    }

    @Test
    fun `설정을 업데이트할 수 있다`() {
        val updated = service.updateSettings(30, 10, 20, 6, true, false)
        assertEquals(30, updated.pomodoroMinutes)
        assertEquals(10, updated.shortBreakMinutes)
        assertEquals(20, updated.longBreakMinutes)
        assertEquals(6, updated.longBreakInterval)
        assertEquals(true, updated.autoStartBreak)
        assertEquals(false, updated.autoStartPomodoro)
    }

    @Test
    fun `시간 범위가 1~120으로 클램핑된다`() {
        val updated = service.updateSettings(0, 200, 15, 4, false, false)
        assertEquals(1, updated.pomodoroMinutes)
        assertEquals(120, updated.shortBreakMinutes)
    }

    @Test
    fun `긴 휴식 간격이 1~10으로 클램핑된다`() {
        val updated = service.updateSettings(25, 5, 15, 20, false, false)
        assertEquals(10, updated.longBreakInterval)
    }
}
