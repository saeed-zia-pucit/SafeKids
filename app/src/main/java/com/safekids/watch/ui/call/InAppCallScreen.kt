package com.safekids.watch.ui.call

import android.view.SurfaceView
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
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.viewinterop.AndroidView
import com.safekids.watch.R
import com.safekids.watch.ui.theme.HarmainPalette

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InAppCallScreen(
    title: String,
    subtitle: String,
    isVideoCall: Boolean,
    remoteUid: Int?,
    agoraBindEpoch: Any? = null,
    speakerOn: Boolean,
    errorMessage: String?,
    bindLocalPreview: (SurfaceView?) -> Unit,
    bindRemoteVideo: (SurfaceView?) -> Unit,
    onToggleSpeaker: () -> Unit,
    onHangUp: () -> Unit,
    modifier: Modifier = Modifier,
) {
    @Suppress("UNUSED_VARIABLE")
    val _agoraBindEpoch = agoraBindEpoch
    BackHandler { onHangUp() }
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = HarmainPalette.Graphite,
        topBar = {
            CenterAlignedTopAppBar(
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.Transparent,
                    scrolledContainerColor = Color.Transparent,
                    titleContentColor = HarmainPalette.WhiteHighlight,
                ),
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            title,
                            style = MaterialTheme.typography.titleMedium,
                            color = HarmainPalette.WhiteHighlight,
                        )
                        Text(
                            subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = HarmainPalette.MutedLabel,
                        )
                    }
                },
            )
        },
    ) { inner ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(inner)
                .background(HarmainPalette.Graphite),
        ) {
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) {
                if (isVideoCall) {
                    val context = LocalContext.current
                    val remoteView = remember {
                        SurfaceView(context).apply { setZOrderMediaOverlay(false) }
                    }
                    AndroidView(
                        factory = { remoteView },
                        update = { bindRemoteVideo(it) },
                        modifier = Modifier.fillMaxSize(),
                    )
                    Card(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp)
                            .size(92.dp, 118.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                    ) {
                        val localView = remember {
                            SurfaceView(context).apply { setZOrderMediaOverlay(true) }
                        }
                        AndroidView(
                            factory = { localView },
                            update = { bindLocalPreview(it) },
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                    DisposableEffect(Unit) {
                        onDispose {
                            bindLocalPreview(null)
                            bindRemoteVideo(null)
                        }
                    }
                } else {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Filled.Call,
                            null,
                            Modifier.size(56.dp),
                            HarmainPalette.Cyan,
                        )
                    }
                }
                if (remoteUid == null && errorMessage.isNullOrBlank()) {
                    CircularProgressIndicator(
                        Modifier.align(Alignment.Center),
                        HarmainPalette.Cyan,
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
                    containerColor = HarmainPalette.GraphiteCard,
                ) {
                    Icon(
                        if (speakerOn) Icons.AutoMirrored.Filled.VolumeUp
                        else Icons.AutoMirrored.Filled.VolumeOff,
                        stringResource(R.string.call_cd_speaker),
                        tint = HarmainPalette.Cyan,
                    )
                }
                FloatingActionButton(
                    onHangUp,
                    Modifier.size(64.dp),
                    shape = CircleShape,
                    containerColor = HarmainPalette.PinkDeep,
                ) {
                    Icon(
                        Icons.Filled.CallEnd,
                        stringResource(R.string.call_cd_hang_up),
                        Modifier.size(32.dp),
                        HarmainPalette.WhiteHighlight,
                    )
                }
            }
        }
    }
}
