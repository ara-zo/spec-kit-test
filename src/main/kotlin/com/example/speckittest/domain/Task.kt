package com.example.speckittest.domain

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Index
import jakarta.persistence.Table
import java.time.LocalDateTime

@Entity
@Table(
    name = "task",
    indexes = [Index(name = "idx_task_display_order", columnList = "display_order")]
)
class Task(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    val id: Long = 0,

    @Column(name = "name", nullable = false, length = 255)
    var name: String,

    @Column(name = "completed", nullable = false)
    var completed: Boolean = false,

    @Column(name = "strikethrough", nullable = false)
    var strikethrough: Boolean = false,

    @Column(name = "display_order", nullable = false)
    var displayOrder: Int,

    @Column(name = "created_at", nullable = false)
    val createdAt: LocalDateTime = LocalDateTime.now()
)
