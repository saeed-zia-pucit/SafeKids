package com.safekids.watch.model

data class CallInvite(
    val parentId: String,
    val callId: String,
    val type: String,
    val clientTimeMs: Long,
)
