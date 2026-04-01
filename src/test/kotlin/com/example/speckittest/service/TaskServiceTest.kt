package com.example.speckittest.service

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.transaction.annotation.Transactional
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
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

    // === 002: 자동 취소선 테스트 ===

    @Test
    fun `다음 미완료 작업에 취소선을 적용할 수 있다`() {
        service.addTask("작업 A")
        service.addTask("작업 B")
        service.addTask("작업 C")

        val result = service.strikethroughNextTask()
        assertEquals("작업 A", result?.name)
        assertTrue(result?.strikethrough ?: false)
        assertTrue(result?.completed ?: false)
    }

    @Test
    fun `이미 취소선인 작업을 건너뛰고 다음 미완료 작업에 취소선을 적용한다`() {
        service.addTask("작업 A")
        service.addTask("작업 B")

        service.strikethroughNextTask() // 작업 A에 취소선
        val result = service.strikethroughNextTask() // 작업 B에 취소선
        assertEquals("작업 B", result?.name)
        assertTrue(result?.strikethrough ?: false)
    }

    @Test
    fun `수동 완료된 작업을 건너뛰고 다음 미완료 작업에 취소선을 적용한다`() {
        val taskA = service.addTask("작업 A")
        service.addTask("작업 B")
        service.toggleTask(taskA.id) // 작업 A 수동 완료

        val result = service.strikethroughNextTask()
        assertEquals("작업 B", result?.name)
    }

    @Test
    fun `모든 작업에 취소선이면 null을 반환한다`() {
        service.addTask("작업 A")
        service.strikethroughNextTask()

        val result = service.strikethroughNextTask()
        assertEquals(null, result)
    }

    @Test
    fun `작업이 없으면 취소선 적용 시 null을 반환한다`() {
        val result = service.strikethroughNextTask()
        assertEquals(null, result)
    }

    @Test
    fun `취소선을 토글할 수 있다`() {
        val task = service.addTask("작업 A")
        service.strikethroughNextTask() // 취소선 + 체크 적용

        val toggled = service.toggleStrikethrough(task.id)
        assertFalse(toggled.strikethrough)
        assertFalse(toggled.completed)

        val toggledBack = service.toggleStrikethrough(task.id)
        assertTrue(toggledBack.strikethrough)
        assertTrue(toggledBack.completed)
    }

    // === 002: 취소선 작업 자동 삭제 테스트 ===

    @Test
    fun `취소선 작업만 삭제하고 수동 완료 작업은 유지한다`() {
        val taskA = service.addTask("작업 A")
        service.addTask("작업 B")
        val taskC = service.addTask("작업 C")

        service.strikethroughNextTask() // 작업 A 취소선
        service.strikethroughNextTask() // 작업 B 취소선
        service.toggleTask(taskC.id) // 작업 C 수동 완료

        val summary = service.deleteStrikethroughTasks(2)
        assertNotNull(summary)
        assertEquals(2, summary!!.totalCompleted)
        assertEquals(2, summary.pomodoroCount)
        assertEquals("작업 A", summary.deletedTasks[0].name)
        assertEquals("작업 B", summary.deletedTasks[1].name)

        val remaining = service.getAllTasks()
        assertEquals(1, remaining.size)
        assertEquals("작업 C", remaining[0].name)
    }

    @Test
    fun `취소선 작업이 없으면 null을 반환한다`() {
        service.addTask("작업 A")
        val summary = service.deleteStrikethroughTasks(0)
        assertNull(summary)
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
