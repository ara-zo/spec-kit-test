package com.example.speckittest.service

import com.example.speckittest.domain.Task
import com.example.speckittest.dto.TaskResponse
import com.example.speckittest.repository.TaskRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class TaskService(
    private val taskRepository: TaskRepository
) {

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
    fun deleteCompletedTasks() {
        taskRepository.deleteByCompletedTrue()
    }

    private fun Task.toResponse() = TaskResponse(
        id = id,
        name = name,
        completed = completed,
        displayOrder = displayOrder
    )
}
