package com.example.speckittest.dto

data class SessionResponse(
    val currentMode: String,
    val remainingSeconds: Int,
    val status: String,
    val pomodoroCount: Int,
    val shortBreakCount: Int,
    val longBreakCount: Int,
    val currentCyclePosition: Int,
    val totalSeconds: Int,
    val autoStartBreak: Boolean,
    val autoStartPomodoro: Boolean
)
