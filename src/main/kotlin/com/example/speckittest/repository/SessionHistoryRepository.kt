package com.example.speckittest.repository

import com.example.speckittest.domain.SessionHistory
import org.springframework.data.jpa.repository.JpaRepository

interface SessionHistoryRepository : JpaRepository<SessionHistory, Long>
