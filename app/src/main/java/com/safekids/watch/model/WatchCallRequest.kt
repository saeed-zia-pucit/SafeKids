package com.safekids.watch.model

data class WatchCallRequest(
    val parentId: String,
    val childId: String,
    val type: String,
    val clientTimeMs: Long,
)
