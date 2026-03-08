package com.example.downloadmanagment

enum class LogLevel {
    INFO, WARNING, ERROR
}

data class LogEntry(
    val timestamp: Long,
    val level: LogLevel,
    val tag: String,
    val message: String
)
