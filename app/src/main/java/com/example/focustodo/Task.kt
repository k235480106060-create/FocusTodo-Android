package com.example.focustodo

data class Task(
    val id: Long,
    val title: String,
    var isCompleted: Boolean = false
)
