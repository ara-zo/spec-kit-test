package com.example.speckittest.dto

data class SettingsResponse(
    val pomodoroMinutes: Int,
    val shortBreakMinutes: Int,
    val longBreakMinutes: Int,
    val longBreakInterval: Int,
    val autoStartBreak: Boolean,
    val autoStartPomodoro: Boolean
)
