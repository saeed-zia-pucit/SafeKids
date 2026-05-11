package com.safekids.watch.ui.parent

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.safekids.watch.call.SafekidsWebRtcCaller
import com.safekids.watch.data.firebase.CallSignalingRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import org.webrtc.VideoTrack
import java.util.concurrent.atomic.AtomicBoolean

class ParentActiveCallViewModel(
    application: Application,
    private val parentId: String,
    private val childId: String,
    private val callId: String,
    private val isVideoCall: Boolean,
    private val signaling: CallSignalingRepository,
) : AndroidViewModel(application) {

    private val rtc = SafekidsWebRtcCaller(application, signaling)
    private val teardownOnce = AtomicBoolean(false)

    val eglBase get() = rtc.eglBase
    val localPreviewTrack get() = rtc.localOutgoingVideoTrack

    var remoteVideoTrack: VideoTrack? by mutableStateOf(null)
        private set
    var speakerOn: Boolean by mutableStateOf(true)
        private set
    var errorMessage: String? by mutableStateOf(null)
        private set

    private val _done = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val done = _done.asSharedFlow()

    init {
        rtc.applyAudioRoute(speakerOn)
        rtc.startCaller(
            scope = viewModelScope,
            parentId = parentId,
            callId = callId,
            video = isVideoCall,
            onRemoteVideo = { t -> remoteVideoTrack = t },
            onError = { errorMessage = it },
        )
        viewModelScope.launch {
            signaling.listenCallEnded(parentId, callId).collect { if (it) teardown(firestore = false) }
        }
    }

    fun toggleSpeaker() {
        speakerOn = !speakerOn
        rtc.applyAudioRoute(speakerOn)
    }

    fun hangUp() {
        teardown(firestore = true)
    }

    private fun teardown(firestore: Boolean) {
        if (!teardownOnce.compareAndSet(false, true)) {
            _done.tryEmit(Unit)
            return
        }
        viewModelScope.launch {
            if (firestore) {
                runCatching { signaling.markEnded(parentId, callId) }
                runCatching { signaling.clearInvite(childId) }
            }
            rtc.disposeAll()
            _done.emit(Unit)
        }
    }

    override fun onCleared() {
        if (!teardownOnce.get()) {
            rtc.disposeAll()
        }
        super.onCleared()
    }

    class Factory(
        private val application: Application,
        private val parentId: String,
        private val childId: String,
        private val callId: String,
        private val isVideoCall: Boolean,
        private val signaling: CallSignalingRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ParentActiveCallViewModel(
                application,
                parentId,
                childId,
                callId,
                isVideoCall,
                signaling,
            ) as T
        }
    }
}
