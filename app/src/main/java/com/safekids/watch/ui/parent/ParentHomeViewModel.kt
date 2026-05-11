package com.safekids.watch.ui.parent

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.safekids.watch.data.firebase.ParentFirebaseRepository
import com.safekids.watch.data.firebase.CallSignalingRepository
import com.safekids.watch.data.model.CallSessionFields
import com.safekids.watch.data.model.ChildDeviceStatus
import com.safekids.watch.data.model.ChildMessageEvent
import com.safekids.watch.data.model.GeofenceExitEvent
import com.safekids.watch.data.model.LocationShareEvent
import com.safekids.watch.data.model.SosEvent
import com.safekids.watch.data.model.WatchRemovedEvent
import com.safekids.watch.data.session.SeenAlertIdsStore
import com.safekids.watch.notification.ParentNotificationHelper
import com.safekids.watch.model.CallInvite
import com.safekids.watch.model.WatchCallRequest
import kotlinx.coroutines.launch

class ParentHomeViewModel(
    application: Application,
    private val parentId: String,
    private val repo: ParentFirebaseRepository,
    private val seenStore: SeenAlertIdsStore,
    private val signaling: CallSignalingRepository,
) : AndroidViewModel(application) {

    var sosEvents: List<SosEvent> by mutableStateOf(emptyList())
        private set

    var locationEvents: List<LocationShareEvent> by mutableStateOf(emptyList())
        private set

    var messageEvents: List<ChildMessageEvent> by mutableStateOf(emptyList())
        private set

    var unreadSosCount: Int by mutableStateOf(0)
        private set

    var unreadLocationCount: Int by mutableStateOf(0)
        private set

    var unreadMessageCount: Int by mutableStateOf(0)
        private set

    var watchEvents: List<WatchRemovedEvent> by mutableStateOf(emptyList())
        private set

    var unreadWatchCount: Int by mutableStateOf(0)
        private set

    var geofenceEvents: List<GeofenceExitEvent> by mutableStateOf(emptyList())
        private set

    var unreadGeofenceCount: Int by mutableStateOf(0)
        private set

    var childDeviceStatus: Map<String, ChildDeviceStatus> by mutableStateOf(emptyMap())
        private set

    var isLoading: Boolean by mutableStateOf(true)
        private set

    var pendingWatchCallRequest: WatchCallRequest? by mutableStateOf(null)
        private set

    init {
        ParentNotificationHelper.ensureChannel(getApplication())
        viewModelScope.launch {
            repo.listenSosEvents(parentId).collect { list ->
                seenStore.processSosSnapshot(parentId, list) { event ->
                    ParentNotificationHelper.notifyNewSos(
                        getApplication(),
                        event.eventId,
                        event.childId,
                    )
                }
                sosEvents = list
                unreadSosCount = list.count { !it.parentRead }
                isLoading = false
            }
        }
        viewModelScope.launch {
            repo.listenLocationEvents(parentId).collect { list ->
                seenStore.processLocationSnapshot(parentId, list) { event ->
                    ParentNotificationHelper.notifyNewLocation(
                        getApplication(),
                        event.eventId,
                        event.childId,
                    )
                }
                locationEvents = list
                unreadLocationCount = list.count { !it.parentRead }
            }
        }
        viewModelScope.launch {
            repo.listenMessageEvents(parentId).collect { list ->
                seenStore.processMessageSnapshot(parentId, list) { event ->
                    ParentNotificationHelper.notifyNewMessage(
                        getApplication(),
                        event.eventId,
                        event.childId,
                    )
                }
                messageEvents = list
                unreadMessageCount = list.count { !it.parentRead }
            }
        }
        viewModelScope.launch {
            repo.listenWatchEvents(parentId).collect { list ->
                seenStore.processWatchSnapshot(parentId, list) { event ->
                    ParentNotificationHelper.notifyWatchRemoved(
                        getApplication(),
                        event.eventId,
                        event.childId,
                    )
                }
                watchEvents = list
                unreadWatchCount = list.count { !it.parentRead }
            }
        }
        viewModelScope.launch {
            repo.listenChildDeviceStatus(parentId).collect { map ->
                childDeviceStatus = map
            }
        }
        viewModelScope.launch {
            repo.listenGeofenceEvents(parentId).collect { list ->
                seenStore.processGeofenceSnapshot(parentId, list) { event ->
                    ParentNotificationHelper.notifyGeofenceExit(
                        getApplication(),
                        event.eventId,
                        event.childId,
                        event.zoneName ?: event.zoneId,
                    )
                }
                geofenceEvents = list
                unreadGeofenceCount = list.count { !it.parentRead }
            }
        }
        viewModelScope.launch {
            signaling.listenWatchCallRequest(parentId).collect { req ->
                pendingWatchCallRequest = req
            }
        }
    }

    fun dismissWatchCallRequest() {
        pendingWatchCallRequest = null
    }

    fun declineWatchCallRequest(req: WatchCallRequest) {
        viewModelScope.launch {
            runCatching { signaling.clearWatchCallRequest(req.parentId) }
            pendingWatchCallRequest = null
        }
    }

    fun acceptWatchCallRequest(
        req: WatchCallRequest,
        onCallReady: (CallInvite) -> Unit,
    ) {
        viewModelScope.launch {
            val type = if (req.type == CallSessionFields.TYPE_VIDEO) {
                CallSessionFields.TYPE_VIDEO
            } else {
                CallSessionFields.TYPE_AUDIO
            }
            runCatching {
                signaling.createCallAndInvite(
                    parentId = req.parentId,
                    childId = req.childId,
                    type = type,
                )
            }.onSuccess { invite ->
                runCatching { signaling.clearWatchCallRequest(req.parentId) }
                pendingWatchCallRequest = null
                onCallReady(invite)
            }
        }
    }

    class Factory(
        private val application: Application,
        private val parentId: String,
        private val repo: ParentFirebaseRepository,
        private val seenStore: SeenAlertIdsStore,
        private val signaling: CallSignalingRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ParentHomeViewModel(application, parentId, repo, seenStore, signaling) as T
        }
    }
}
