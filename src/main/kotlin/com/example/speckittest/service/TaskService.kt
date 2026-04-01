package com.example.speckittest.service

import com.example.speckittest.domain.Task
import com.example.speckittest.dto.CompletedTasksSummary
import com.example.speckittest.dto.DeletedTaskInfo
import com.example.speckittest.dto.TaskResponse
import com.example.speckittest.repository.TaskRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class TaskService(
    private val taskRepository: TaskRepository
) {

    private val log = LoggerFactory.getLogger(javaClass)

    fun getAllTasks(): List<TaskResponse> =
        taskRepository.findAllByOrderByDisplayOrderAsc().map { it.toResponse() }

    @Transactional
    fun addTask(name: String): TaskResponse {
        require(name.isNotBlank()) { "작업명은 비어있을 수 없습니다" }
        require(name.length <= 255) { "작업명은 255자를 초과할 수 없습니다" }

        val nextOrder = taskRepository.findMaxDisplayOrder() + 1
        val task = taskRepository.save(Task(name = name.trim(), displayOrder = nextOrder))
        return task.toResponse()
    }

    @Transactional
    fun toggleTask(id: Long): TaskResponse {
        val task = taskRepository.findById(id)
            .orElseThrow { NoSuchElementException("작업을 찾을 수 없습니다: id=$id") }
        task.completed = !task.completed
        taskRepository.save(task)
        return task.toResponse()
    }

    @Transactional
    fun deleteTask(id: Long) {
        if (!taskRepository.existsById(id)) {
            throw NoSuchElementException("작업을 찾을 수 없습니다: id=$id")
        }
        taskRepository.deleteById(id)
    }

    @Transactional
    fun strikethroughNextTask(): TaskResponse? {
        val task = taskRepository.findFirstByStrikethroughFalseAndCompletedFalseOrderByDisplayOrderAsc()
            ?: return null
        task.strikethrough = true
        task.completed = true
        taskRepository.save(task)
        return task.toResponse()
    }

    @Transactional
    fun toggleStrikethrough(id: Long): TaskResponse {
        val task = taskRepository.findById(id)
            .orElseThrow { NoSuchElementException("작업을 찾을 수 없습니다: id=$id") }
        task.strikethrough = !task.strikethrough
        task.completed = task.strikethrough
        taskRepository.save(task)
        return task.toResponse()
    }

    @Transactional
    fun deleteStrikethroughTasks(pomodoroCount: Int): CompletedTasksSummary? {
        val strikethroughTasks = taskRepository.findAllByStrikethroughTrueOrderByDisplayOrderAsc()
        if (strikethroughTasks.isEmpty()) return null

        val deletedTaskInfos = strikethroughTasks.map { DeletedTaskInfo(name = it.name, displayOrder = it.displayOrder) }
        taskRepository.deleteByStrikethroughTrue()

        log.info("취소선 작업 자동 삭제: {}개, 뽀모도로 {}회", deletedTaskInfos.size, pomodoroCount)

        return CompletedTasksSummary(
            deletedTasks = deletedTaskInfos,
            totalCompleted = deletedTaskInfos.size,
            pomodoroCount = pomodoroCount
        )
    }

    @Transactional
    fun deleteCompletedTasks() {
        taskRepository.deleteByCompletedTrue()
    }

    private fun Task.toResponse() = TaskResponse(
        id = id,
        name = name,
        completed = completed,
        strikethrough = strikethrough,
        displayOrder = displayOrder
    )
}
