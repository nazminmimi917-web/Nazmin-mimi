package com.example.data.model

import java.io.File

sealed interface DownloadState {
    data object Idle : DownloadState
    
    data object CheckingUpdate : DownloadState
    
    data class Downloading(
        val progress: Float, // 0.0f to 1.0f
        val percentage: Int, // 0 to 100
        val downloadedBytes: Long,
        val totalBytes: Long,
        val speedFormatted: String,
        val etaFormatted: String
    ) : DownloadState
    
    data class DownloadComplete(
        val apkFile: File,
        val fileSizeFormatted: String,
        val isVerified: Boolean = true,
        val sha256: String
    ) : DownloadState
    
    data class Installing(
        val apkFile: File
    ) : DownloadState
    
    data class Error(
        val message: String,
        val canRetry: Boolean = true
    ) : DownloadState
}
