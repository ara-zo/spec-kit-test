package com.example.speckittest.repository

import com.example.speckittest.domain.Settings
import org.springframework.data.jpa.repository.JpaRepository

interface SettingsRepository : JpaRepository<Settings, Long>
