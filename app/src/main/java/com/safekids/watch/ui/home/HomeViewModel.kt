package com.safekids.watch.ui.home

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.safekids.watch.R
import com.safekids.watch.data.firebase.CallSignalingRepository
import com.safekids.watch.data.firebase.ChildFirebaseRepository
import com.safekids.watch.data.location.DeviceLocationHelper
import com.safekids.watch.data.model.CallSessionFields
import com.safekids.watch.data.model.ChildSession
import com.safekids.watch.geofence.ChildGeofenceRegistrar
import com.safekids.watch.model.CallInvite
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

class HomeViewModel(
    application: Application,
    private val session: ChildSession,
    private val firebase: ChildFirebaseRepository,
    private val locationHelper: DeviceLocationHelper,
    private val signaling: CallSignalingRepository,
) : AndroidViewModel(application) {

    companion object {
        private const val INVITE_MAX_AGE_MS = 300_000L
    }

    init {
        viewModelScope.launch {
            firebase.listenGeofenceZonesForChild(session.parentId, session.childId).collect { zones ->
                ChildGeofenceRegistrar.sync(getApplication(), zones, session)
            }
        }
        viewModelScope.launch {
            signaling.listenInvite(session.childId).collect { inv ->
                incomingCallInvite = inv?.takeIf { isFreshInvite(it) }
            }
        }
    }

    var incomingCallInvite: CallInvite? by mutableStateOf(null)
        private set

    var outboundCallBanner: String? by mutableStateOf(null)
        private set

    fun clearIncomingCallInvite() {
        incomingCallInvite = null
    }

    private fun isFreshInvite(inv: CallInvite): Boolean {
        val t = inv.clientTimeMs
        if (t <= 0L) return true
        val age = System.currentTimeMillis() - t
        // Accept moderate clock skew between parent/watch devices.
        return kotlin.math.abs(age) <= INVITE_MAX_AGE_MS
    }

    fun declineIncomingCall(inv: CallInvite) {
        viewModelScope.launch {
            runCatching { signaling.markEnded(inv.parentId, inv.callId) }
            runCatching { signaling.clearInvite(session.childId) }
            incomingCallInvite = null
        }
    }

    fun requestParentCall(audioOnly: Boolean) {
        viewModelScope.launch {
            outboundCallBanner = null
            val type = if (audioOnly) {
                CallSessionFields.TYPE_AUDIO
            } else {
                CallSessionFields.TYPE_VIDEO
            }
            firebase.publishWatchCallRequest(session, type).fold(
                onSuccess = {
                    outboundCallBanner =
                        getApplication<Application>().getString(R.string.watch_call_request_sent)
                },
                onFailure = {
                    outboundCallBanner =
                        getApplication<Application>().getString(R.string.watch_call_request_failed)
                },
            )
            delay(4000)
            outboundCallBanner = null
        }
    }

    override fun onCleared() {
        ChildGeofenceRegistrar.removeAll(getApplication())
        super.onCleared()
    }

    sealed interface SosUiState {
        data object Idle : SosUiState
        data object Sending : SosUiState
        data object Sent : SosUiState
    }

    sealed interface LocationShareUiState {
        data object Idle : LocationShareUiState
        data object Sending : LocationShareUiState
        data object Sent : LocationShareUiState
    }

    sealed interface MessageUiState {
        data object Idle : MessageUiState
        data object Sending : MessageUiState
        data object Sent : MessageUiState
    }

    sealed interface WatchRemovedUiState {
        data object Idle : WatchRemovedUiState
        data object Sending : WatchRemovedUiState
        data object Sent : WatchRemovedUiState
    }

    var sosState: SosUiState by mutableStateOf(SosUiState.Idle)
        private set

    var locationShareState: LocationShareUiState by mutableStateOf(LocationShareUiState.Idle)
        private set

    var messageState: MessageUiState by mutableStateOf(MessageUiState.Idle)
        private set

    var watchRemovedState: WatchRemovedUiState by mutableStateOf(WatchRemovedUiState.Idle)
        private set

    /** Shown in error dialog; null when no error. */
    var sosErrorCode: String? by mutableStateOf(null)
        private set

    var locationErrorCode: String? by mutableStateOf(null)
        private set

    var messageErrorCode: String? by mutableStateOf(null)
        private set

    var watchRemovedErrorCode: String? by mutableStateOf(null)
        private set

    fun sendSos() {
        if (sosState is SosUiState.Sending) return
        viewModelScope.launch {
            sosState = SosUiState.Sending
            sosErrorCode = null
            val clientTimeMs = System.currentTimeMillis()
            val coords = locationHelper.getBestLocation()
            val result = firebase.sendSos(
                session = session,
                lat = coords?.first,
                lng = coords?.second,
                clientTimeMs = clientTimeMs,
            )
            result.fold(
                onSuccess = {
                    sosState = SosUiState.Sent
                },
                onFailure = { e ->
                    sosState = SosUiState.Idle
                    sosErrorCode = mapErrorCode(e)
                },
            )
        }
    }

    fun sendLocationShare() {
        if (locationShareState is LocationShareUiState.Sending) return
        viewModelScope.launch {
            locationShareState = LocationShareUiState.Sending
            locationErrorCode = null
            val clientTimeMs = System.currentTimeMillis()
            val coords = locationHelper.getBestLocation()
            if (coords == null) {
                locationShareState = LocationShareUiState.Idle
                locationErrorCode = "location_unavailable"
                return@launch
            }
            val (lat, lng) = coords
            val result = firebase.sendLocationShare(
                session = session,
                lat = lat,
                lng = lng,
                clientTimeMs = clientTimeMs,
            )
            result.fold(
                onSuccess = {
                    locationShareState = LocationShareUiState.Sent
                },
                onFailure = { e ->
                    locationShareState = LocationShareUiState.Idle
                    locationErrorCode = mapErrorCode(e)
                },
            )
        }
    }

    fun dismissSosError() {
        sosErrorCode = null
    }

    fun dismissLocationError() {
        locationErrorCode = null
    }

    fun sendPredefinedMessage(messageKey: String) {
        if (messageState is MessageUiState.Sending) return
        viewModelScope.launch {
            messageState = MessageUiState.Sending
            messageErrorCode = null
            val clientTimeMs = System.currentTimeMillis()
            val result = firebase.sendPredefinedMessage(
                session = session,
                messageKey = messageKey,
                clientTimeMs = clientTimeMs,
            )
            result.fold(
                onSuccess = {
                    messageState = MessageUiState.Sent
                },
                onFailure = { e ->
                    messageState = MessageUiState.Idle
                    messageErrorCode = mapErrorCode(e)
                },
            )
        }
    }

    fun dismissMessageError() {
        messageErrorCode = null
    }

    fun sendWatchRemoved() {
        if (watchRemovedState is WatchRemovedUiState.Sending) return
        viewModelScope.launch {
            watchRemovedState = WatchRemovedUiState.Sending
            watchRemovedErrorCode = null
            val clientTimeMs = System.currentTimeMillis()
            val result = firebase.sendWatchRemoved(
                session = session,
                clientTimeMs = clientTimeMs,
            )
            result.fold(
                onSuccess = {
                    watchRemovedState = WatchRemovedUiState.Sent
                },
                onFailure = { e ->
                    watchRemovedState = WatchRemovedUiState.Idle
                    watchRemovedErrorCode = mapErrorCode(e)
                },
            )
        }
    }

    fun dismissWatchRemovedError() {
        watchRemovedErrorCode = null
    }

    fun syncBatteryToParent(batteryPercent: Int?) {
        val pct = batteryPercent ?: return
        viewModelScope.launch {
            firebase.updateChildDeviceStatus(session, pct)
        }
    }

    private fun mapErrorCode(e: Throwable): String =
        when (val msg = e.message) {
            "network", "permission_denied", "unknown" -> msg
            else -> "unknown"
        }

    class Factory(
        private val application: Application,
        private val session: ChildSession,
        private val firebase: ChildFirebaseRepository,
        private val locationHelper: DeviceLocationHelper,
        private val signaling: CallSignalingRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return HomeViewModel(
                application,
                session,
                firebase,
                locationHelper,
                signaling,
            ) as T
        }
    }
}
