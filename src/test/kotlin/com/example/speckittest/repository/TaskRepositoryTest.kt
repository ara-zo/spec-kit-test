package com.example.speckittest.repository

import com.example.speckittest.domain.Task
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.transaction.annotation.Transactional
import kotlin.test.assertEquals

@SpringBootTest
@Transactional
class TaskRepositoryTest {

    @Autowired
    lateinit var repository: TaskRepository

    @Test
    fun `display_order 순으로 조회할 수 있다`() {
        repository.save(Task(name = "작업 B", displayOrder = 2))
        repository.save(Task(name = "작업 A", displayOrder = 1))
        val tasks = repository.findAllByOrderByDisplayOrderAsc()
        assertEquals("작업 A", tasks[0].name)
        assertEquals("작업 B", tasks[1].name)
    }

    @Test
    fun `최대 display_order를 조회할 수 있다`() {
        repository.save(Task(name = "작업 1", displayOrder = 5))
        repository.save(Task(name = "작업 2", displayOrder = 10))
        assertEquals(10, repository.findMaxDisplayOrder())
    }

    @Test
    fun `완료된 작업을 일괄 삭제할 수 있다`() {
        val task1 = repository.save(Task(name = "완료", displayOrder = 1, completed = true))
        repository.save(Task(name = "미완료", displayOrder = 2, completed = false))
        val deleted = repository.deleteByCompletedTrue()
        assertEquals(1, deleted)
        assertEquals(1, repository.count())
    }
}
