package com.example.downloadmanagment

data class DownloadItem(
    val fileName: String,
    var progress: Int,
    var isPaused: Boolean,
    var downloadId: Long = -1L
)
