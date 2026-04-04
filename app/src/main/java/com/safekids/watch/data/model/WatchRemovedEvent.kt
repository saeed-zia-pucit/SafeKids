package com.safekids.watch.data.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot

data class WatchRemovedEvent(
    val eventId: String,
    val childId: String,
    val parentId: String,
    val createdAtMillis: Long?,
    val clientTimeMs: Long?,
    val status: String?,
    val type: String?,
    val parentRead: Boolean,
)

object WatchRemovedEventFields {
    const val CHILD_ID = "childId"
    const val PARENT_ID = "parentId"
    const val CLIENT_TIME_MS = "clientTimeMs"
    const val CREATED_AT = "createdAt"
    const val TYPE = "type"
    const val STATUS = "status"
    const val SOURCE = "source"
    const val CLIENT_EVENT_ID = "clientEventId"
    const val PARENT_READ = "parentRead"
    const val TYPE_WATCH_REMOVED = "watch_removed"
    const val STATUS_OPEN = "open"
    const val SOURCE_CHILD_APP = "child_app"
}

object WatchRemovedEventMapper {
    fun from(
        snapshot: DocumentSnapshot,
        parentIdFallback: String,
    ): WatchRemovedEvent {
        val createdAt: Timestamp? = snapshot.getTimestamp(WatchRemovedEventFields.CREATED_AT)
        val clientTimeMs: Long? = snapshot.getLong(WatchRemovedEventFields.CLIENT_TIME_MS)
        val childId: String = snapshot.getString(WatchRemovedEventFields.CHILD_ID) ?: ""
        val parentId: String = snapshot.getString(WatchRemovedEventFields.PARENT_ID) ?: parentIdFallback
        val status: String? = snapshot.getString(WatchRemovedEventFields.STATUS)
        val type: String? = snapshot.getString(WatchRemovedEventFields.TYPE)
        val parentRead: Boolean = snapshot.getBoolean(WatchRemovedEventFields.PARENT_READ) ?: false

        return WatchRemovedEvent(
            eventId = snapshot.id,
            childId = childId,
            parentId = parentId,
            createdAtMillis = createdAt?.toDate()?.time,
            clientTimeMs = clientTimeMs,
            status = status,
            type = type,
            parentRead = parentRead,
        )
    }
}
