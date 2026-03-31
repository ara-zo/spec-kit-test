package com.example.speckittest.service

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.transaction.annotation.Transactional
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@SpringBootTest
@Transactional
class TaskServiceTest {

    @Autowired
    lateinit var service: TaskService

    @Test
    fun `작업을 추가할 수 있다`() {
        val task = service.addTask("테스트 작업")
        assertEquals("테스트 작업", task.name)
        assertFalse(task.completed)
    }

    @Test
    fun `빈 이름으로 작업 추가 시 예외가 발생한다`() {
        assertThrows<IllegalArgumentException> {
            service.addTask("   ")
        }
    }

    @Test
    fun `모든 작업을 조회할 수 있다`() {
        service.addTask("작업 1")
        service.addTask("작업 2")
        val tasks = service.getAllTasks()
        assertEquals(2, tasks.size)
    }

    @Test
    fun `작업 완료 상태를 토글할 수 있다`() {
        val task = service.addTask("토글 테스트")
        val toggled = service.toggleTask(task.id)
        assertTrue(toggled.completed)
        val toggledBack = service.toggleTask(task.id)
        assertFalse(toggledBack.completed)
    }

    @Test
    fun `작업을 삭제할 수 있다`() {
        val task = service.addTask("삭제 테스트")
        service.deleteTask(task.id)
        assertEquals(0, service.getAllTasks().size)
    }

    @Test
    fun `존재하지 않는 작업 삭제 시 예외가 발생한다`() {
        assertThrows<NoSuchElementException> {
            service.deleteTask(999L)
        }
    }

    @Test
    fun `완료된 작업을 일괄 삭제할 수 있다`() {
        val task1 = service.addTask("작업 1")
        service.addTask("작업 2")
        service.toggleTask(task1.id) // 작업 1 완료
        service.deleteCompletedTasks()
        val remaining = service.getAllTasks()
        assertEquals(1, remaining.size)
        assertEquals("작업 2", remaining[0].name)
    }
}
