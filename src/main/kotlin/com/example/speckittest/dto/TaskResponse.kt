package com.example.speckittest.dto

data class TaskResponse(
    val id: Long,
    val name: String,
    val completed: Boolean,
    val displayOrder: Int
)
