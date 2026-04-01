package com.example.speckittest.dto

data class TaskResponse(
    val id: Long,
    val name: String,
    val completed: Boolean,
    val strikethrough: Boolean,
    val displayOrder: Int
)
