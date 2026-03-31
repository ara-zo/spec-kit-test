package com.example.speckittest.repository

import com.example.speckittest.domain.PomodoroSession
import org.springframework.data.jpa.repository.JpaRepository

interface PomodoroSessionRepository : JpaRepository<PomodoroSession, Long>
