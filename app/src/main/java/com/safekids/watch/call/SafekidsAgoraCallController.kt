package com.safekids.watch.call

import android.app.Application
import android.os.Handler
import android.os.Looper
import android.view.SurfaceView
import com.safekids.watch.BuildConfig
import io.agora.rtc2.ChannelMediaOptions
import io.agora.rtc2.Constants
import io.agora.rtc2.IRtcEngineEventHandler
import io.agora.rtc2.RtcEngine
import io.agora.rtc2.RtcEngineConfig
import io.agora.rtc2.video.VideoCanvas
import java.util.concurrent.atomic.AtomicBoolean

class SafekidsAgoraCallController(
    private val app: Application,
    private val onRemoteUid: (Int?) -> Unit,
    private val onRtcError: (Int) -> Unit,
) {
    private val mainHandler = Handler(Looper.getMainLooper())
    private var engine: RtcEngine? = null
    private var publishVideo = false
    private val disposed = AtomicBoolean(false)

    val rtcEngine: RtcEngine? get() = engine

    fun createEngine(): String? {
        val appId = BuildConfig.AGORA_APP_ID.trim()
        if (appId.isEmpty()) return "missing_agora_app_id"
        if (engine != null) return null
        val handler = object : IRtcEngineEventHandler() {
            override fun onUserJoined(uid: Int, elapsed: Int) {
                mainHandler.post { onRemoteUid(uid) }
            }

            override fun onUserOffline(uid: Int, reason: Int) {
                mainHandler.post { onRemoteUid(null) }
            }

            override fun onError(err: Int) {
                mainHandler.post { onRtcError(err) }
            }
        }
        return try {
            val config = RtcEngineConfig().apply {
                mContext = app
                mAppId = appId
                mEventHandler = handler
            }
            engine = RtcEngine.create(config)
            null
        } catch (e: Exception) {
            e.message ?: "agora_engine_create_failed"
        }
    }

    fun joinChannel(channel: String, uid: Int, video: Boolean): String? {
        val e = engine ?: return "agora_engine_null"
        publishVideo = video
        if (video) {
            e.enableVideo()
            e.startPreview()
        } else {
            e.disableVideo()
        }
        val token = BuildConfig.AGORA_TOKEN.trim()
        val options = ChannelMediaOptions().apply {
            clientRoleType = Constants.CLIENT_ROLE_BROADCASTER
            channelProfile = Constants.CHANNEL_PROFILE_COMMUNICATION
            publishMicrophoneTrack = true
            publishCameraTrack = video
        }
        return try {
            val code = e.joinChannel(token, channel, uid, options)
            if (code == 0) null else "agora_join_$code"
        } catch (ex: Exception) {
            ex.message ?: "agora_join_failed"
        }
    }

    fun bindLocalPreview(surface: SurfaceView?) {
        val e = engine ?: return
        if (!publishVideo) {
            e.setupLocalVideo(null)
            return
        }
        if (surface == null) {
            e.setupLocalVideo(null)
            return
        }
        e.setupLocalVideo(VideoCanvas(surface, VideoCanvas.RENDER_MODE_HIDDEN, 0))
    }

    fun bindRemoteVideo(surface: SurfaceView?, remoteUid: Int?) {
        val e = engine ?: return
        if (!publishVideo) return
        if (surface == null || remoteUid == null) return
        e.setupRemoteVideo(VideoCanvas(surface, VideoCanvas.RENDER_MODE_FIT, remoteUid))
    }

    fun setSpeakerphone(on: Boolean) {
        engine?.setEnableSpeakerphone(on)
    }

    fun dispose() {
        if (!disposed.compareAndSet(false, true)) return
        val e = engine ?: return
        engine = null
        try {
            e.stopPreview()
        } catch (_: Exception) {
        }
        try {
            e.leaveChannel()
        } catch (_: Exception) {
        }
        try {
            e.setupLocalVideo(null)
        } catch (_: Exception) {
        }
        try {
            RtcEngine.destroy()
        } catch (_: Exception) {
        }
    }
}
