package com.safekids.watch.data.model

data class ChildSession(
    val childId: String,
    /** Family / parent id (same string parent enters in parent app). */
    val parentId: String,
)
