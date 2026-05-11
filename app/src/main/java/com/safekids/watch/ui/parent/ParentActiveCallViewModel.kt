package com.safekids.watch.ui.parent

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.safekids.watch.call.AgoraCallChannel
import com.safekids.watch.call.SafekidsAgoraCallController
import com.safekids.watch.data.firebase.CallSignalingRepository
import io.agora.rtc2.RtcEngine
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean

class ParentActiveCallViewModel(
    application: Application,
    private val parentId: String,
    private val childId: String,
    private val callId: String,
    private val isVideoCall: Boolean,
    private val signaling: CallSignalingRepository,
) : AndroidViewModel(application) {

    private val channel = AgoraCallChannel.channelName(parentId, callId)
    private val agora = SafekidsAgoraCallController(
        application,
        onRemoteUid = { uid -> remoteUid = uid },
        onRtcError = { code -> errorMessage = "agora_err_$code" },
    )
    private val teardownOnce = AtomicBoolean(false)

    var rtcEngineForUi: RtcEngine? by mutableStateOf(null)
        private set

    var remoteUid: Int? by mutableStateOf(null)
        private set
    var speakerOn: Boolean by mutableStateOf(true)
        private set
    var errorMessage: String? by mutableStateOf(null)
        private set

    private val _done = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val done = _done.asSharedFlow()

    init {
        viewModelScope.launch {
            val createErr = agora.createEngine()
            if (createErr != null) {
                errorMessage = createErr
                return@launch
            }
            rtcEngineForUi = agora.rtcEngine
            agora.setSpeakerphone(speakerOn)
            val joinErr = agora.joinChannel(channel, AgoraCallChannel.UID_PARENT, isVideoCall)
            if (joinErr != null) {
                errorMessage = joinErr
                rtcEngineForUi = null
                agora.dispose()
                return@launch
            }
        }
        viewModelScope.launch {
            signaling.listenCallEnded(parentId, callId).collect { if (it) teardown(firestore = false) }
        }
    }

    fun bindLocalPreview(view: android.view.SurfaceView?) {
        agora.bindLocalPreview(view)
    }

    fun bindRemoteVideo(view: android.view.SurfaceView?) {
        agora.bindRemoteVideo(view, remoteUid)
    }

    fun toggleSpeaker() {
        speakerOn = !speakerOn
        agora.setSpeakerphone(speakerOn)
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
            rtcEngineForUi = null
            agora.dispose()
            _done.emit(Unit)
        }
    }

    override fun onCleared() {
        if (!teardownOnce.get()) {
            agora.dispose()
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
