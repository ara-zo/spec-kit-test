package com.example.speckittest.domain

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table

@Entity
@Table(name = "settings")
class Settings(
    @Id
    @Column(name = "id")
    val id: Long = 1,

    @Column(name = "pomodoro_minutes", nullable = false)
    var pomodoroMinutes: Int = 25,

    @Column(name = "short_break_minutes", nullable = false)
    var shortBreakMinutes: Int = 5,

    @Column(name = "long_break_minutes", nullable = false)
    var longBreakMinutes: Int = 15,

    @Column(name = "long_break_interval", nullable = false)
    var longBreakInterval: Int = 4,

    @Column(name = "auto_start_break", nullable = false)
    var autoStartBreak: Boolean = false,

    @Column(name = "auto_start_pomodoro", nullable = false)
    var autoStartPomodoro: Boolean = false
)
