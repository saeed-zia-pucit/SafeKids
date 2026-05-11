package com.safekids.watch.call

object AgoraCallChannel {
    const val UID_PARENT = 10_001
    const val UID_CHILD = 10_002

    fun channelName(parentId: String, callId: String): String {
        val raw = "${parentId}_$callId"
        val cleaned = buildString(raw.length) {
            for (c in raw) {
                when {
                    c.isLetterOrDigit() -> append(c)
                    c == '_' || c == '-' -> append('_')
                }
            }
        }
        return (if (cleaned.isNotBlank()) cleaned else "call").take(64)
    }
}
