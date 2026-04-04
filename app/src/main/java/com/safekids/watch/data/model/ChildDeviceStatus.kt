package com.safekids.watch.data.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot

data class ChildDeviceStatus(
    val childId: String,
    val parentId: String,
    val batteryPercent: Int?,
    val updatedAtMillis: Long?,
)

object ChildDeviceStatusFields {
    const val CHILD_ID = "childId"
    const val PARENT_ID = "parentId"
    const val BATTERY_PERCENT = "batteryPercent"
    const val UPDATED_AT = "updatedAt"
}

object ChildDeviceStatusMapper {
    fun from(
        snapshot: DocumentSnapshot,
        parentIdFallback: String,
    ): ChildDeviceStatus {
        val childId = snapshot.id
        val parentId = snapshot.getString(ChildDeviceStatusFields.PARENT_ID) ?: parentIdFallback
        val battery = snapshot.getLong(ChildDeviceStatusFields.BATTERY_PERCENT)?.toInt()
        val updatedAt: Timestamp? = snapshot.getTimestamp(ChildDeviceStatusFields.UPDATED_AT)
        return ChildDeviceStatus(
            childId = childId,
            parentId = parentId,
            batteryPercent = battery,
            updatedAtMillis = updatedAt?.toDate()?.time,
        )
    }
}
