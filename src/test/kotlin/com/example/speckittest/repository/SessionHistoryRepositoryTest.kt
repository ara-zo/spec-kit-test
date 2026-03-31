package com.example.speckittest.repository

import com.example.speckittest.domain.SessionHistory
import com.example.speckittest.domain.TimerMode
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime
import kotlin.test.assertEquals

@SpringBootTest
@Transactional
class SessionHistoryRepositoryTest {

    @Autowired
    lateinit var repository: SessionHistoryRepository

    @Test
    fun `세션 이력을 저장하고 조회할 수 있다`() {
        val history = SessionHistory(
            mode = TimerMode.POMODORO,
            durationMinutes = 25,
            startedAt = LocalDateTime.now().minusMinutes(25),
            completedAt = LocalDateTime.now()
        )
        val saved = repository.save(history)
        val found = repository.findById(saved.id)
        assertEquals(true, found.isPresent)
        assertEquals(TimerMode.POMODORO, found.get().mode)
        assertEquals(25, found.get().durationMinutes)
    }
}
