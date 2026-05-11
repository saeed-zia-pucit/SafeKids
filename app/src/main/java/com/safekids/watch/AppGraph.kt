package com.safekids.watch

import android.content.Context
import com.safekids.watch.data.firebase.CallSignalingRepository
import com.safekids.watch.data.firebase.ChildFirebaseRepository
import com.safekids.watch.data.firebase.ParentFirebaseRepository
import com.safekids.watch.data.session.ParentSessionStore
import com.safekids.watch.data.session.SeenAlertIdsStore
import com.safekids.watch.data.location.DeviceLocationHelper
import com.safekids.watch.data.session.ChildSessionStore

object AppGraph {

    private lateinit var appContext: Context

    fun init(context: Context) {
        if (::appContext.isInitialized) return
        appContext = context.applicationContext
    }

    val sessionStore: ChildSessionStore by lazy { ChildSessionStore(appContext) }
    val parentSessionStore: ParentSessionStore by lazy { ParentSessionStore(appContext) }
    val seenAlertIdsStore: SeenAlertIdsStore by lazy { SeenAlertIdsStore(appContext) }

    val firebase: ChildFirebaseRepository by lazy { ChildFirebaseRepository() }
    val callSignaling: CallSignalingRepository by lazy { CallSignalingRepository() }
    val parentFirebase: ParentFirebaseRepository by lazy { ParentFirebaseRepository() }

    val locationHelper: DeviceLocationHelper by lazy { DeviceLocationHelper(appContext) }
}
