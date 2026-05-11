package com.safekids.watch.ui.child

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.safekids.watch.call.SafekidsWebRtcCallee
import com.safekids.watch.data.firebase.CallSignalingRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import org.webrtc.VideoTrack
import java.util.concurrent.atomic.AtomicBoolean

class ChildActiveCallViewModel(
    application: Application,
    private val parentId: String,
    private val childId: String,
    private val callId: String,
    private val isVideoCall: Boolean,
    private val signaling: CallSignalingRepository,
) : AndroidViewModel(application) {

    private val rtc = SafekidsWebRtcCallee(application, signaling)
    private val teardownOnce = AtomicBoolean(false)

    val eglBase get() = rtc.eglBase
    val localPreviewTrack get() = rtc.localOutgoingVideoTrack

    var remoteVideoTrack: VideoTrack? by mutableStateOf(null)
        private set
    var speakerOn: Boolean by mutableStateOf(false)
        private set
    var errorMessage: String? by mutableStateOf(null)
        private set

    private val _done = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val done = _done.asSharedFlow()

    init {
        rtc.applyAudioRoute(speakerOn)
        rtc.startCallee(
            scope = viewModelScope,
            parentId = parentId,
            callId = callId,
            video = isVideoCall,
            onRemoteVideo = { t -> remoteVideoTrack = t },
            onError = { errorMessage = it },
        )
        viewModelScope.launch {
            signaling.listenCallEnded(parentId, callId).collect { if (it) teardown() }
        }
    }

    fun toggleSpeaker() {
        speakerOn = !speakerOn
        rtc.applyAudioRoute(speakerOn)
    }

    fun hangUp() {
        teardown(firestore = true)
    }

    private fun teardown(firestore: Boolean = true) {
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
            return ChildActiveCallViewModel(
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
