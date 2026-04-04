package com.safekids.watch.data.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot

data class ChildMessageEvent(
    val eventId: String,
    val childId: String,
    val parentId: String,
    val messageKey: String,
    val createdAtMillis: Long?,
    val clientTimeMs: Long?,
    val parentRead: Boolean,
)

object ChildMessageEventFields {
    const val CHILD_ID = "childId"
    const val PARENT_ID = "parentId"
    const val MESSAGE_KEY = "messageKey"
    const val CLIENT_TIME_MS = "clientTimeMs"
    const val CREATED_AT = "createdAt"
    const val TYPE = "type"
    const val STATUS = "status"
    const val SOURCE = "source"
    const val CLIENT_EVENT_ID = "clientEventId"
    const val PARENT_READ = "parentRead"
    const val TYPE_PREDEFINED_MESSAGE = "predefined_message"
    const val STATUS_OPEN = "open"
    const val SOURCE_CHILD_APP = "child_app"
}

object ChildMessageEventMapper {
    fun from(snapshot: DocumentSnapshot, parentIdFallback: String): ChildMessageEvent {
        val createdAt: Timestamp? = snapshot.getTimestamp(ChildMessageEventFields.CREATED_AT)
        val clientTimeMs: Long? = snapshot.getLong(ChildMessageEventFields.CLIENT_TIME_MS)
        val childId: String = snapshot.getString(ChildMessageEventFields.CHILD_ID) ?: ""
        val parentId: String = snapshot.getString(ChildMessageEventFields.PARENT_ID) ?: parentIdFallback
        val messageKey: String = snapshot.getString(ChildMessageEventFields.MESSAGE_KEY) ?: ""
        val parentRead: Boolean = snapshot.getBoolean(ChildMessageEventFields.PARENT_READ) ?: false

        return ChildMessageEvent(
            eventId = snapshot.id,
            childId = childId,
            parentId = parentId,
            messageKey = messageKey,
            createdAtMillis = createdAt?.toDate()?.time,
            clientTimeMs = clientTimeMs,
            parentRead = parentRead,
        )
    }
}
