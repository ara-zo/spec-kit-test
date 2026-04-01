package com.example.speckittest.repository

import com.example.speckittest.domain.Task
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query

interface TaskRepository : JpaRepository<Task, Long> {

    fun findAllByOrderByDisplayOrderAsc(): List<Task>

    fun findFirstByStrikethroughFalseAndCompletedFalseOrderByDisplayOrderAsc(): Task?

    fun findAllByStrikethroughTrueOrderByDisplayOrderAsc(): List<Task>

    @Modifying
    @Query("DELETE FROM Task t WHERE t.completed = true")
    fun deleteByCompletedTrue(): Int

    @Modifying
    @Query("DELETE FROM Task t WHERE t.strikethrough = true")
    fun deleteByStrikethroughTrue(): Int

    @Query("SELECT COALESCE(MAX(t.displayOrder), 0) FROM Task t")
    fun findMaxDisplayOrder(): Int
}
