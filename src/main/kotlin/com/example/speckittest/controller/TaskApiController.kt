package com.example.speckittest.controller

import com.example.speckittest.dto.TaskRequest
import com.example.speckittest.dto.TaskResponse
import com.example.speckittest.service.TaskService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/tasks")
class TaskApiController(
    private val taskService: TaskService
) {

    @GetMapping
    fun getAllTasks(): ResponseEntity<List<TaskResponse>> =
        ResponseEntity.ok(taskService.getAllTasks())

    @PostMapping
    fun addTask(@RequestBody request: TaskRequest): ResponseEntity<TaskResponse> =
        ResponseEntity.status(HttpStatus.CREATED).body(taskService.addTask(request.name))

    @PatchMapping("/{id}/toggle")
    fun toggleTask(@PathVariable id: Long): ResponseEntity<TaskResponse> =
        ResponseEntity.ok(taskService.toggleTask(id))

    @PatchMapping("/{id}/strikethrough")
    fun toggleStrikethrough(@PathVariable id: Long): ResponseEntity<TaskResponse> =
        ResponseEntity.ok(taskService.toggleStrikethrough(id))

    @DeleteMapping("/{id}")
    fun deleteTask(@PathVariable id: Long): ResponseEntity<Void> {
        taskService.deleteTask(id)
        return ResponseEntity.noContent().build()
    }

    @DeleteMapping("/completed")
    fun deleteCompletedTasks(): ResponseEntity<Void> {
        taskService.deleteCompletedTasks()
        return ResponseEntity.noContent().build()
    }
}
