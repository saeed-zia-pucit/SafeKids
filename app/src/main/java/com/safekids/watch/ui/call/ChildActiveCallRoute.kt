package com.safekids.watch.ui.call

import android.Manifest
import android.app.Application
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.safekids.watch.R
import com.safekids.watch.data.firebase.CallSignalingRepository
import com.safekids.watch.data.model.ChildSession
import com.safekids.watch.ui.child.ChildActiveCallViewModel

@Composable
fun ChildActiveCallRoute(
    session: ChildSession,
    parentId: String,
    callId: String,
    isVideoCall: Boolean,
    signaling: CallSignalingRepository,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ctx = LocalContext.current
    val app = ctx.applicationContext as Application
    var granted by remember(isVideoCall) { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { granted = it.values.all { ok -> ok } }

    LaunchedEffect(isVideoCall) {
        val need = buildList {
            add(Manifest.permission.RECORD_AUDIO)
            if (isVideoCall) add(Manifest.permission.CAMERA)
        }
        granted = need.all {
            ContextCompat.checkSelfPermission(ctx, it) == PackageManager.PERMISSION_GRANTED
        }
        if (!granted) launcher.launch(need.toTypedArray())
    }

    if (!granted) {
        BackHandler { onFinished() }
        Box(
            Modifier.fillMaxSize().padding(16.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                stringResource(R.string.call_need_permissions),
                style = MaterialTheme.typography.bodySmall,
            )
        }
        return
    }

    val vm: ChildActiveCallViewModel = viewModel(
        factory = ChildActiveCallViewModel.Factory(
            app,
            parentId,
            session.childId,
            callId,
            isVideoCall,
            signaling,
        ),
    )

    LaunchedEffect(vm) {
        vm.done.collect { onFinished() }
    }

    InAppCallScreen(
        title = stringResource(R.string.call_screen_title),
        subtitle = if (isVideoCall) stringResource(R.string.call_screen_video)
        else stringResource(R.string.call_screen_audio),
        isVideoCall = isVideoCall,
        remoteUid = vm.remoteUid,
        agoraBindEpoch = vm.rtcEngineForUi,
        speakerOn = vm.speakerOn,
        errorMessage = vm.errorMessage,
        bindLocalPreview = vm::bindLocalPreview,
        bindRemoteVideo = vm::bindRemoteVideo,
        onToggleSpeaker = vm::toggleSpeaker,
        onHangUp = vm::hangUp,
        modifier = modifier,
    )
}
