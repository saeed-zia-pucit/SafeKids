package com.safekids.watch.ui.call

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.safekids.watch.R
import org.webrtc.EglBase
import org.webrtc.RendererCommon
import org.webrtc.SurfaceViewRenderer
import org.webrtc.VideoTrack

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InAppCallScreen(
    title: String,
    subtitle: String,
    isVideoCall: Boolean,
    eglBase: EglBase,
    remoteVideoTrack: VideoTrack?,
    localVideoTrack: VideoTrack?,
    speakerOn: Boolean,
    errorMessage: String?,
    onToggleSpeaker: () -> Unit,
    onHangUp: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler { onHangUp() }
    val ctx = eglBase.eglBaseContext
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(title, style = MaterialTheme.typography.titleMedium)
                        Text(subtitle, style = MaterialTheme.typography.bodySmall)
                    }
                },
            )
        },
    ) { inner ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(inner)
                .background(MaterialTheme.colorScheme.background),
        ) {
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) {
                if (isVideoCall) {
                    RemoteVideo(eglCtx = ctx, track = remoteVideoTrack, Modifier.fillMaxSize())
                    if (localVideoTrack != null) {
                        LocalPip(ctx, localVideoTrack, Modifier.align(Alignment.TopEnd).padding(12.dp))
                    }
                } else {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Filled.Call,
                            null,
                            Modifier.size(56.dp),
                            MaterialTheme.colorScheme.primary,
                        )
                    }
                }
                if (remoteVideoTrack == null && errorMessage.isNullOrBlank()) {
                    CircularProgressIndicator(
                        Modifier.align(Alignment.Center),
                        MaterialTheme.colorScheme.primary,
                    )
                }
            }
            if (!errorMessage.isNullOrBlank()) {
                Text(
                    errorMessage,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
                Spacer(Modifier.height(6.dp))
            }
            Row(
                Modifier.fillMaxWidth().padding(bottom = 22.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FloatingActionButton(
                    onToggleSpeaker,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                ) {
                    Icon(
                        if (speakerOn) Icons.AutoMirrored.Filled.VolumeUp
                        else Icons.AutoMirrored.Filled.VolumeOff,
                        stringResource(R.string.call_cd_speaker),
                    )
                }
                FloatingActionButton(
                    onHangUp,
                    Modifier.size(64.dp),
                    shape = CircleShape,
                    containerColor = MaterialTheme.colorScheme.error,
                ) {
                    Icon(
                        Icons.Filled.CallEnd,
                        stringResource(R.string.call_cd_hang_up),
                        Modifier.size(32.dp),
                        MaterialTheme.colorScheme.onError,
                    )
                }
            }
        }
    }
}

@Composable
private fun RemoteVideo(
    eglCtx: EglBase.Context,
    track: VideoTrack?,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val view = remember(eglCtx) {
        SurfaceViewRenderer(context).apply {
            init(eglCtx, null)
            setScalingType(RendererCommon.ScalingType.SCALE_ASPECT_FIT)
            setEnableHardwareScaler(true)
        }
    }
    DisposableEffect(track, view) {
        val t = track
        if (t != null) t.addSink(view)
        onDispose { if (t != null) t.removeSink(view) }
    }
    DisposableEffect(Unit) {
        onDispose {
            try {
                view.release()
            } catch (_: Exception) {
            }
        }
    }
    AndroidView({ view }, modifier)
}

@Composable
private fun LocalPip(eglCtx: EglBase.Context, track: VideoTrack, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val view = remember(eglCtx) {
        SurfaceViewRenderer(context).apply {
            init(eglCtx, null)
            setMirror(true)
            setScalingType(RendererCommon.ScalingType.SCALE_ASPECT_FILL)
            setEnableHardwareScaler(true)
        }
    }
    DisposableEffect(track, view) {
        track.addSink(view)
        onDispose { track.removeSink(view) }
    }
    DisposableEffect(Unit) {
        onDispose {
            try {
                view.release()
            } catch (_: Exception) {
            }
        }
    }
    Card(
        modifier.size(92.dp, 118.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
    ) {
        AndroidView({ view }, Modifier.fillMaxSize())
    }
}
