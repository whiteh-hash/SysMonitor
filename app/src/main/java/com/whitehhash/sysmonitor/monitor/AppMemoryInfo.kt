package com.whitehhash.sysmonitor.monitor

data class AppMemoryInfo(
    val packageName: String,
    val appName: String,
    val memoryMb: Int
)
