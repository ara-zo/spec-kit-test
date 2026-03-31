package com.example.speckittest.config

import com.example.speckittest.domain.PomodoroSession
import com.example.speckittest.domain.Settings
import com.example.speckittest.repository.PomodoroSessionRepository
import com.example.speckittest.repository.SettingsRepository
import org.slf4j.LoggerFactory
import org.springframework.boot.ApplicationArguments
import org.springframework.boot.ApplicationRunner
import org.springframework.stereotype.Component

@Component
class DataInitializer(
    private val settingsRepository: SettingsRepository,
    private val pomodoroSessionRepository: PomodoroSessionRepository
) : ApplicationRunner {

    private val log = LoggerFactory.getLogger(javaClass)

    override fun run(args: ApplicationArguments) {
        if (settingsRepository.count() == 0L) {
            settingsRepository.save(Settings())
            log.info("기본 설정 레코드 생성 완료")
        }

        if (pomodoroSessionRepository.count() == 0L) {
            pomodoroSessionRepository.save(PomodoroSession())
            log.info("초기 뽀모도로 세션 레코드 생성 완료")
        }
    }
}
