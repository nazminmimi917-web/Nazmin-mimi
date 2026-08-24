package com.example.data.model

data class AppReleaseInfo(
    val appName: String = "AM Power",
    val tagline: String = "AI Trading Chart Scanner",
    val currentVersion: String = "1.0.0",
    val currentVersionCode: Int = 100,
    val latestVersion: String = "1.2.4",
    val latestVersionCode: Int = 124,
    val apkFileName: String = "AMPower-v1.2.4-release.apk",
    val fileSizeFormatted: String = "28.4 MB",
    val totalBytes: Long = 29_779_520L, // ~28.4 MB
    val releaseDate: String = "August 2026",
    val sha256Checksum: String = "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855",
    val officialDownloadUrl: String = "https://github.com/ampower-trading/releases/releases/download/v1.2.4/AMPower-v1.2.4-release.apk",
    val mirrorDownloadUrl: String = "https://ampower.ai/downloads/latest/AMPower-latest.apk",
    val changelog: List<String> = listOf(
        "AI Neural Chart Scanner 2.0 with Realtime Candlestick Pattern Recognition",
        "Added Wyckoff Accumulation & Fair Value Gap (FVG) automated detection",
        "Instant One-Tap APK Installer with enhanced Android 14+ background engine",
        "Ultra-low latency price feed streaming & multi-timeframe breakout alarms",
        "Zero account mandate: 100% public instant access for all traders"
    ),
    val isUpdateAvailable: Boolean = true
)
