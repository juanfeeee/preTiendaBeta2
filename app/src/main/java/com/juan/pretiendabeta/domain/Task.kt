package com.juan.pretiendabeta.domain

import java.util.Date

// Modelo de Tarea (SIN anotaciones de Room)
data class Task(
    val id: Long = System.currentTimeMillis(), // ID simple
    val title: String,
    val description: String?,
    val isCompleted: Boolean = false,
    val priority: Priority = Priority.LOW,
    val createdAt: Date = Date()
)

// Puedes poner el Enum en el mismo archivo
enum class Priority { LOW, MEDIUM, HIGH }