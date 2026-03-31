package com.example.speckittest.dto

data class SettingsRequest(
    val pomodoroMinutes: Int,
    val shortBreakMinutes: Int,
    val longBreakMinutes: Int,
    val longBreakInterval: Int,
    val autoStartBreak: Boolean,
    val autoStartPomodoro: Boolean
)
