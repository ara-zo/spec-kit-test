package com.example.speckittest.dto

data class ErrorResponse(
    val code: String,
    val message: String,
    val details: List<String> = emptyList()
)
