package com.safekids.watch.ui.navigation

object Routes {
    // Role selection
    const val RoleSelect = "role_select"

    // Child flow
    const val Pairing = "pairing"
    const val ChildHome = "child_home"
    const val ChildPredefinedMessages = "child_predefined_messages"

    // Parent flow
    const val ParentLogin = "parent_login"
    const val ParentHome = "parent_home"
    const val ParentAddChild = "parent_add_child"
    const val ParentSosList = "parent_sos_list"
    const val ParentSosDetail = "parent_sos_detail/{eventId}"
    const val ParentLocationList = "parent_location_list"
    const val ParentLocationDetail = "parent_location_detail/{eventId}"
    const val ParentMessageList = "parent_message_list"
    const val ParentWatchList = "parent_watch_list"
    const val ParentGeofence = "parent_geofence"
    const val ParentGeofenceMap = "parent_geofence_map"
}
