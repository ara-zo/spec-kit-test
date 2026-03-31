package com.example.speckittest.domain

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table

@Entity
@Table(name = "pomodoro_session")
class PomodoroSession(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    val id: Long = 0,

    @Enumerated(EnumType.STRING)
    @Column(name = "current_mode", nullable = false, length = 20)
    var currentMode: TimerMode = TimerMode.POMODORO,

    @Column(name = "remaining_seconds", nullable = false)
    var remainingSeconds: Int = 1500,

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    var status: SessionStatus = SessionStatus.IDLE,

    @Column(name = "pomodoro_count", nullable = false)
    var pomodoroCount: Int = 0,

    @Column(name = "short_break_count", nullable = false)
    var shortBreakCount: Int = 0,

    @Column(name = "long_break_count", nullable = false)
    var longBreakCount: Int = 0,

    @Column(name = "current_cycle_position", nullable = false)
    var currentCyclePosition: Int = 0
)
