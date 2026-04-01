package com.example.speckittest.dto

data class CompletedTasksSummary(
    val deletedTasks: List<DeletedTaskInfo>,
    val totalCompleted: Int,
    val pomodoroCount: Int
)

data class DeletedTaskInfo(
    val name: String,
    val displayOrder: Int
)
