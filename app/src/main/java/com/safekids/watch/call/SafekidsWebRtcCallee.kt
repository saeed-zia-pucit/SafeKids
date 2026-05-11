package com.safekids.watch.call

import android.app.Application
import android.media.AudioManager
import com.google.firebase.firestore.ListenerRegistration
import com.safekids.watch.data.firebase.CallSignalingRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import org.webrtc.Camera2Enumerator
import org.webrtc.CameraEnumerator
import org.webrtc.DataChannel
import org.webrtc.DefaultVideoDecoderFactory
import org.webrtc.DefaultVideoEncoderFactory
import org.webrtc.EglBase
import org.webrtc.IceCandidate
import org.webrtc.MediaConstraints
import org.webrtc.MediaStream
import org.webrtc.PeerConnection
import org.webrtc.PeerConnectionFactory
import org.webrtc.RtpReceiver
import org.webrtc.SdpObserver
import org.webrtc.SessionDescription
import org.webrtc.SurfaceTextureHelper
import org.webrtc.VideoCapturer
import org.webrtc.VideoSource
import org.webrtc.VideoTrack
import java.util.Collections
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

private val stun: PeerConnection.IceServer =
    PeerConnection.IceServer.builder("stun:stun.l.google.com:19302").createIceServer()

private const val STREAM_ID = "safekids"

class SafekidsWebRtcCallee(
    private val app: Application,
    private val signaling: CallSignalingRepository,
    private val io: ExecutorService = Executors.newSingleThreadExecutor(),
) {
    val eglBase: EglBase = EglBase.create()
    private var factory: PeerConnectionFactory? = null
    private var pc: PeerConnection? = null
    private var capturer: VideoCapturer? = null
    private var captureHelper: SurfaceTextureHelper? = null
    private var remoteIce: ListenerRegistration? = null

    var localOutgoingVideoTrack: VideoTrack? = null
        private set
    private var remoteVideoTrack: VideoTrack? = null

    private val pendingIce = ConcurrentLinkedQueue<IceCandidate>()
    private var remoteSdpApplied = false
    private val jobs = mutableListOf<Job>()
    private var offerConsumed = false
    private val disposed = AtomicBoolean(false)

    private fun factory(): PeerConnectionFactory {
        factory?.let { return it }
        PeerConnectionFactory.initialize(
            PeerConnectionFactory.InitializationOptions.builder(app).createInitializationOptions(),
        )
        val f = PeerConnectionFactory.builder()
            .setVideoEncoderFactory(DefaultVideoEncoderFactory(eglBase.eglBaseContext, true, true))
            .setVideoDecoderFactory(DefaultVideoDecoderFactory(eglBase.eglBaseContext))
            .createPeerConnectionFactory()
        factory = f
        return f
    }

    private fun cam(): VideoCapturer? {
        val en: CameraEnumerator = Camera2Enumerator(app)
        en.deviceNames.firstOrNull { en.isFrontFacing(it) }?.let {
            return en.createCapturer(it, null)
        }
        return en.deviceNames.firstOrNull()?.let { en.createCapturer(it, null) }
    }

    private fun addTracks(video: Boolean) {
        val f = factory()
        val p = pc ?: return
        val au = f.createAudioSource(MediaConstraints())
        val at = f.createAudioTrack("a0", au)
        at.setEnabled(true)
        p.addTrack(at, Collections.singletonList(STREAM_ID))
        if (video) {
            val cap = cam() ?: return
            capturer = cap
            val vs = f.createVideoSource(false)
            captureHelper = SurfaceTextureHelper.create("Cap", eglBase.eglBaseContext)
            cap.initialize(captureHelper, app, vs.capturerObserver)
            cap.startCapture(720, 1280, 30)
            val vt = f.createVideoTrack("v0", vs)
            vt.setEnabled(true)
            localOutgoingVideoTrack = vt
            p.addTrack(vt, Collections.singletonList(STREAM_ID))
        } else {
            localOutgoingVideoTrack = null
        }
    }

    private fun queueOrAdd(candidate: IceCandidate) {
        val p = pc ?: return
        if (remoteSdpApplied) p.addIceCandidate(candidate) else pendingIce.add(candidate)
    }

    private fun flushIce() {
        val p = pc ?: return
        remoteSdpApplied = true
        while (true) pendingIce.poll()?.let { p.addIceCandidate(it) } ?: break
    }

    fun startCallee(
        scope: CoroutineScope,
        parentId: String,
        callId: String,
        video: Boolean,
        onRemoteVideo: (VideoTrack?) -> Unit,
        onError: (String) -> Unit,
    ) {
        disposePeerOnly()
        remoteSdpApplied = false
        offerConsumed = false
        pendingIce.clear()
        val peer = factory().createPeerConnection(
            PeerConnection.RTCConfiguration(listOf(stun)).apply {
                sdpSemantics = PeerConnection.SdpSemantics.UNIFIED_PLAN
            },
            object : PeerConnection.Observer {
                override fun onSignalingChange(s: PeerConnection.SignalingState?) {}
                override fun onIceConnectionChange(s: PeerConnection.IceConnectionState?) {}
                override fun onIceConnectionReceivingChange(r: Boolean) {}
                override fun onIceGatheringChange(s: PeerConnection.IceGatheringState?) {}
                override fun onIceCandidate(c: IceCandidate?) {
                    c?.let {
                        scope.launch {
                            signaling.addIceCandidate(parentId, callId, fromCaller = false, it)
                        }
                    }
                }
                override fun onIceCandidatesRemoved(c: Array<out IceCandidate>?) {}
                override fun onAddStream(s: MediaStream?) {}
                override fun onRemoveStream(s: MediaStream?) {}
                override fun onDataChannel(c: DataChannel?) {}
                override fun onRenegotiationNeeded() {}
                override fun onAddTrack(r: RtpReceiver?, streams: Array<out MediaStream>?) {
                    (r?.track() as? VideoTrack)?.let {
                        remoteVideoTrack = it
                        onRemoteVideo(it)
                    }
                }
                override fun onConnectionChange(state: PeerConnection.PeerConnectionState) {}
            },
        ) ?: run {
            onError("pc_create_failed")
            return
        }
        pc = peer
        addTracks(video)
        remoteIce = signaling.attachRemoteIceListener(parentId, callId, calleeSide = true) { c ->
            io.execute { queueOrAdd(c) }
        }

        jobs += scope.launch {
            signaling.listenOfferSdp(parentId, callId).distinctUntilChanged().collect { offer ->
                if (offer.isNullOrBlank() || offerConsumed) return@collect
                offerConsumed = true
                io.execute {
                    peer.setRemoteDescription(
                        object : SdpObserver {
                            override fun onCreateSuccess(p0: SessionDescription?) {}
                            override fun onSetSuccess() {
                                flushIce()
                                peer.createAnswer(
                                    object : SdpObserver {
                                        override fun onCreateSuccess(desc: SessionDescription?) {
                                            if (desc == null) return
                                            peer.setLocalDescription(
                                                object : SdpObserver {
                                                    override fun onCreateSuccess(p0: SessionDescription?) {}
                                                    override fun onSetSuccess() {
                                                        scope.launch {
                                                            try {
                                                                signaling.setAnswerSdp(
                                                                    parentId,
                                                                    callId,
                                                                    desc.description,
                                                                )
                                                            } catch (e: Exception) {
                                                                onError(e.message ?: "answer_write")
                                                            }
                                                        }
                                                    }
                                                    override fun onCreateFailure(error: String?) {}
                                                    override fun onSetFailure(error: String?) {
                                                        onError(error ?: "local_sdp_failed")
                                                    }
                                                },
                                                desc,
                                            )
                                        }
                                        override fun onSetSuccess() {}
                                        override fun onCreateFailure(error: String?) {
                                            onError(error ?: "answer_failed")
                                        }
                                        override fun onSetFailure(error: String?) {}
                                    },
                                    MediaConstraints(),
                                )
                            }
                            override fun onCreateFailure(error: String?) {}
                            override fun onSetFailure(error: String?) {
                                onError(error ?: "remote_offer_failed")
                            }
                        },
                        SessionDescription(SessionDescription.Type.OFFER, offer),
                    )
                }
            }
        }
    }

    fun disposePeerOnly() {
        jobs.forEach { it.cancel() }
        jobs.clear()
        remoteIce?.remove()
        remoteIce = null
        try {
            capturer?.stopCapture()
        } catch (_: Exception) {
        }
        capturer?.dispose()
        capturer = null
        captureHelper?.dispose()
        captureHelper = null
        pc?.close()
        pc?.dispose()
        pc = null
        remoteVideoTrack = null
        localOutgoingVideoTrack = null
        remoteSdpApplied = false
        offerConsumed = false
        pendingIce.clear()
    }

    fun disposeAll() {
        if (!disposed.compareAndSet(false, true)) return
        disposePeerOnly()
        factory?.dispose()
        factory = null
        try {
            eglBase.release()
        } catch (_: Exception) {
        }
        io.shutdown()
    }

    fun applyAudioRoute(speaker: Boolean) {
        val am = app.getSystemService(Application.AUDIO_SERVICE) as AudioManager
        am.mode = AudioManager.MODE_IN_COMMUNICATION
        @Suppress("DEPRECATION")
        am.isSpeakerphoneOn = speaker
    }
}
