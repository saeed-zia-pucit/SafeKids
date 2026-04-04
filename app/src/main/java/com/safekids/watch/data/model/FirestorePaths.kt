package com.safekids.watch.data.model

/**
 * No Firebase Auth — identity is the id you enter; session is stored locally until logout.
 *
 * children/{childId}
 *   parentId: string
 *   displayName: string?
 *   active: bool
 *   createdAt: timestamp
 *
 * parents/{parentId}/sos_events/{eventId}
 *   childId, parentId, createdAt, type, status, source, clientEventId,
 *   lat?, lng?, clientTimeMs, parentRead
 *
 * parents/{parentId}/location_events/{eventId}
 *   childId, parentId, createdAt, type location_share, lat, lng, clientTimeMs, parentRead
 *
 * parents/{parentId}/message_events/{eventId}
 *   childId, parentId, createdAt, type predefined_message, messageKey, clientTimeMs, parentRead
 *
 * Parent app: query `parents/{parentId}/sos_events` where `parentId` matches the id in local session.
 */
object FirestorePaths {
    const val PARENTS = "parents"
    const val CHILDREN = "children"
    const val SOS_EVENTS = "sos_events"
    const val LOCATION_EVENTS = "location_events"
    const val MESSAGE_EVENTS = "message_events"
    const val WATCH_EVENTS = "watch_events"
    const val CHILD_DEVICE_STATUS = "child_device_status"
    const val GEOFENCES = "geofences"
    const val GEOFENCE_EVENTS = "geofence_events"
}

object ChildFields {
    const val PARENT_ID = "parentId"
    const val LEGACY_PARENT_UID = "parentUid"
    const val DISPLAY_NAME = "displayName"
    const val ACTIVE = "active"
    const val CREATED_AT = "createdAt"
}

object SosEventFields {
    const val CHILD_ID = "childId"
    const val PARENT_ID = "parentId"
    const val LAT = "lat"
    const val LNG = "lng"
    /** Epoch millis on device when SOS was sent (in addition to server [CREATED_AT]). */
    const val CLIENT_TIME_MS = "clientTimeMs"
    const val CREATED_AT = "createdAt"
    const val TYPE = "type"
    const val STATUS = "status"
    const val SOURCE = "source"
    const val CLIENT_EVENT_ID = "clientEventId"
    const val PARENT_READ = "parentRead"
    const val TYPE_SOS = "sos"
    const val STATUS_OPEN = "open"
    const val SOURCE_CHILD_APP = "child_app"
}
