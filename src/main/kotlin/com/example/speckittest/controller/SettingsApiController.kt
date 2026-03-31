package com.example.speckittest.controller

import com.example.speckittest.dto.SettingsRequest
import com.example.speckittest.dto.SettingsResponse
import com.example.speckittest.service.SettingsService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/settings")
class SettingsApiController(
    private val settingsService: SettingsService
) {

    @GetMapping
    fun getSettings(): ResponseEntity<SettingsResponse> =
        ResponseEntity.ok(settingsService.getSettingsResponse())

    @PutMapping
    fun updateSettings(@RequestBody request: SettingsRequest): ResponseEntity<SettingsResponse> =
        ResponseEntity.ok(
            settingsService.updateSettings(
                pomodoroMinutes = request.pomodoroMinutes,
                shortBreakMinutes = request.shortBreakMinutes,
                longBreakMinutes = request.longBreakMinutes,
                longBreakInterval = request.longBreakInterval,
                autoStartBreak = request.autoStartBreak,
                autoStartPomodoro = request.autoStartPomodoro
            )
        )
}
