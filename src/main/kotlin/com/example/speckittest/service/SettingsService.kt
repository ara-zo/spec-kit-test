package com.example.speckittest.service

import com.example.speckittest.domain.Settings
import com.example.speckittest.dto.SettingsResponse
import com.example.speckittest.repository.SettingsRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class SettingsService(
    private val settingsRepository: SettingsRepository
) {

    fun getSettings(): Settings =
        settingsRepository.findById(1L)
            .orElseThrow { NoSuchElementException("설정을 찾을 수 없습니다") }

    fun getSettingsResponse(): SettingsResponse {
        val settings = getSettings()
        return SettingsResponse(
            pomodoroMinutes = settings.pomodoroMinutes,
            shortBreakMinutes = settings.shortBreakMinutes,
            longBreakMinutes = settings.longBreakMinutes,
            longBreakInterval = settings.longBreakInterval,
            autoStartBreak = settings.autoStartBreak,
            autoStartPomodoro = settings.autoStartPomodoro
        )
    }

    @Transactional
    fun updateSettings(
        pomodoroMinutes: Int,
        shortBreakMinutes: Int,
        longBreakMinutes: Int,
        longBreakInterval: Int,
        autoStartBreak: Boolean,
        autoStartPomodoro: Boolean
    ): SettingsResponse {
        val settings = getSettings()

        settings.pomodoroMinutes = pomodoroMinutes.coerceIn(1, 120)
        settings.shortBreakMinutes = shortBreakMinutes.coerceIn(1, 120)
        settings.longBreakMinutes = longBreakMinutes.coerceIn(1, 120)
        settings.longBreakInterval = longBreakInterval.coerceIn(1, 10)
        settings.autoStartBreak = autoStartBreak
        settings.autoStartPomodoro = autoStartPomodoro

        settingsRepository.save(settings)
        return SettingsResponse(
            pomodoroMinutes = settings.pomodoroMinutes,
            shortBreakMinutes = settings.shortBreakMinutes,
            longBreakMinutes = settings.longBreakMinutes,
            longBreakInterval = settings.longBreakInterval,
            autoStartBreak = settings.autoStartBreak,
            autoStartPomodoro = settings.autoStartPomodoro
        )
    }
}
