package com.safekids.watch.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.VideoCall
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Watch
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.safekids.watch.R
import com.safekids.watch.data.model.CallSessionFields
import com.safekids.watch.data.model.ChildSession
import com.safekids.watch.model.CallInvite
import com.safekids.watch.ui.theme.WatchLikeMinTouch
import com.safekids.watch.ui.theme.isCompactWatch
import com.safekids.watch.ui.theme.watchContentMaxWidth
import com.safekids.watch.util.BatteryHelper
import com.safekids.watch.util.hasLocationPermission

private data class HomeTile(
    val labelRes: Int,
    val icon: ImageVector,
    val containerColor: Color,
    val contentColor: Color,
    val action: HomeTileAction,
    val testTag: String,
)

private enum class HomeTileAction {
    Sos,
    LocationShare,
    CallParentAudio,
    CallParentVideo,
    Messages,
    WatchRemoved,
    Logout,
}

@Composable
fun HomeScreen(
    session: ChildSession,
    sosState: HomeViewModel.SosUiState,
    sosErrorCode: String?,
    locationShareState: HomeViewModel.LocationShareUiState,
    locationErrorCode: String?,
    watchRemovedState: HomeViewModel.WatchRemovedUiState,
    watchRemovedErrorCode: String?,
    onSosClick: () -> Unit,
    onLocationShareClick: () -> Unit,
    /** Called when action needs location; pass the action as [then] to run after the system dialog. */
    onRequestLocationPermission: (then: () -> Unit) -> Unit,
    onDismissSosError: () -> Unit,
    onDismissLocationError: () -> Unit,
    onWatchRemovedClick: () -> Unit,
    onDismissWatchRemovedError: () -> Unit,
    onMessagesClick: () -> Unit,
    onLogout: () -> Unit,
    onSyncBattery: (Int?) -> Unit,
    outboundCallBanner: String?,
    onNotifyParentAudioCall: () -> Unit,
    onNotifyParentVideoCall: () -> Unit,
    incomingCallInvite: CallInvite?,
    onAcceptIncomingCall: (CallInvite) -> Unit,
    onDeclineIncomingCall: (CallInvite) -> Unit,
    modifier: Modifier = Modifier,
) {
    val sosErrorMessage = when (sosErrorCode) {
        "network" -> stringResource(R.string.error_network)
        "permission_denied" -> stringResource(R.string.error_permission)
        "unknown" -> stringResource(R.string.sos_error_unknown)
        null -> null
        else -> stringResource(R.string.sos_error_unknown)
    }

    val locationErrorMessage = when (locationErrorCode) {
        "network" -> stringResource(R.string.error_network)
        "permission_denied" -> stringResource(R.string.error_permission)
        "location_unavailable" -> stringResource(R.string.location_share_error_no_fix)
        "unknown" -> stringResource(R.string.location_share_error_unknown)
        null -> null
        else -> stringResource(R.string.location_share_error_unknown)
    }

    val watchRemovedErrorMessage = when (watchRemovedErrorCode) {
        "network" -> stringResource(R.string.error_network)
        "permission_denied" -> stringResource(R.string.error_permission)
        "unknown" -> stringResource(R.string.watch_removed_error_unknown)
        null -> null
        else -> stringResource(R.string.watch_removed_error_unknown)
    }

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(session.childId) {
        onSyncBattery(BatteryHelper.getBatteryPercent(context))
    }
    DisposableEffect(lifecycleOwner, session.childId) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                onSyncBattery(BatteryHelper.getBatteryPercent(context))
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    if (sosErrorCode != null && sosErrorMessage != null) {
        AlertDialog(
            onDismissRequest = onDismissSosError,
            title = { Text(stringResource(R.string.error_dialog_title_sos)) },
            text = { Text(sosErrorMessage) },
            confirmButton = {
                TextButton(onClick = onDismissSosError) {
                    Text(stringResource(R.string.error_dialog_ok))
                }
            },
        )
    }

    if (locationErrorCode != null && locationErrorMessage != null) {
        AlertDialog(
            onDismissRequest = onDismissLocationError,
            title = { Text(stringResource(R.string.error_dialog_title_location_share)) },
            text = { Text(locationErrorMessage) },
            confirmButton = {
                TextButton(onClick = onDismissLocationError) {
                    Text(stringResource(R.string.error_dialog_ok))
                }
            },
        )
    }

    if (watchRemovedErrorCode != null && watchRemovedErrorMessage != null) {
        AlertDialog(
            onDismissRequest = onDismissWatchRemovedError,
            title = { Text(stringResource(R.string.error_dialog_title_watch_removed)) },
            text = { Text(watchRemovedErrorMessage) },
            confirmButton = {
                TextButton(onClick = onDismissWatchRemovedError) {
                    Text(stringResource(R.string.error_dialog_ok))
                }
            },
        )
    }

    if (incomingCallInvite != null) {
        val isVideo = incomingCallInvite.type == CallSessionFields.TYPE_VIDEO
        AlertDialog(
            onDismissRequest = { onDeclineIncomingCall(incomingCallInvite) },
            title = { Text(stringResource(R.string.incoming_call_title)) },
            text = {
                Text(
                    if (isVideo) stringResource(R.string.incoming_call_body_video)
                    else stringResource(R.string.incoming_call_body_audio),
                )
            },
            confirmButton = {
                TextButton(onClick = { onAcceptIncomingCall(incomingCallInvite) }) {
                    Text(stringResource(R.string.incoming_call_accept))
                }
            },
            dismissButton = {
                TextButton(onClick = { onDeclineIncomingCall(incomingCallInvite) }) {
                    Text(stringResource(R.string.incoming_call_decline))
                }
            },
        )
    }

    val scheme = MaterialTheme.colorScheme

    val tiles = listOf(
        HomeTile(
            labelRes = R.string.tile_sos,
            icon = Icons.Filled.Warning,
            containerColor = scheme.errorContainer,
            contentColor = scheme.onErrorContainer,
            action = HomeTileAction.Sos,
            testTag = "home_tile_sos",
        ),
        HomeTile(
            labelRes = R.string.tile_share_location,
            icon = Icons.Filled.LocationOn,
            containerColor = scheme.primaryContainer,
            contentColor = scheme.onPrimaryContainer,
            action = HomeTileAction.LocationShare,
            testTag = "home_tile_share_location",
        ),
        HomeTile(
            labelRes = R.string.tile_call_audio,
            icon = Icons.Filled.Call,
            containerColor = scheme.secondaryContainer,
            contentColor = scheme.onSecondaryContainer,
            action = HomeTileAction.CallParentAudio,
            testTag = "home_tile_call_audio",
        ),
        HomeTile(
            labelRes = R.string.tile_call_video,
            icon = Icons.Filled.VideoCall,
            containerColor = scheme.tertiaryContainer,
            contentColor = scheme.onTertiaryContainer,
            action = HomeTileAction.CallParentVideo,
            testTag = "home_tile_call_video",
        ),
        HomeTile(
            labelRes = R.string.tile_messages_child,
            icon = Icons.AutoMirrored.Filled.Chat,
            containerColor = scheme.secondaryContainer,
            contentColor = scheme.onSecondaryContainer,
            action = HomeTileAction.Messages,
            testTag = "home_tile_messages",
        ),
        HomeTile(
            labelRes = R.string.tile_watch_removed_child,
            icon = Icons.Filled.Watch,
            containerColor = scheme.tertiaryContainer,
            contentColor = scheme.onTertiaryContainer,
            action = HomeTileAction.WatchRemoved,
            testTag = "home_tile_watch_removed",
        ),
        HomeTile(
            labelRes = R.string.tile_logout,
            icon = Icons.Filled.Close,
            containerColor = scheme.surfaceVariant,
            contentColor = scheme.onSurfaceVariant,
            action = HomeTileAction.Logout,
            testTag = "home_tile_logout",
        ),
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 6.dp),
    ) {
        val compactWatch = isCompactWatch(maxWidth)
        val columns = if (compactWatch) 1 else 2
        val tileHeight: Dp = if (compactWatch) 50.dp else 58.dp
        val topSafePadding: Dp = if (compactWatch) 14.dp else 10.dp
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = watchContentMaxWidth(maxWidth))
                .padding(top = topSafePadding, bottom = 4.dp)
                .align(Alignment.TopCenter),
        ) {
            Text(
                text = stringResource(R.string.home_title),
                style = MaterialTheme.typography.labelLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                text = stringResource(R.string.home_child_id_label, session.childId),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(4.dp))

            if (!outboundCallBanner.isNullOrBlank()) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = scheme.primaryContainer.copy(alpha = 0.45f),
                ) {
                    Text(
                        text = outboundCallBanner,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        textAlign = TextAlign.Center,
                    )
                }
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(columns),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                contentPadding = PaddingValues(bottom = 8.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                items(tiles, key = { it.labelRes }) { tile ->
                    val enabled = when (tile.action) {
                        HomeTileAction.Sos -> sosState !is HomeViewModel.SosUiState.Sending
                        HomeTileAction.LocationShare ->
                            locationShareState !is HomeViewModel.LocationShareUiState.Sending
                        HomeTileAction.CallParentAudio,
                        HomeTileAction.CallParentVideo,
                        -> true
                        HomeTileAction.Messages -> true
                        HomeTileAction.WatchRemoved ->
                            watchRemovedState !is HomeViewModel.WatchRemovedUiState.Sending
                        HomeTileAction.Logout -> true
                    }
                    HomeAppIconTile(
                        label = stringResource(tile.labelRes),
                        icon = tile.icon,
                        containerColor = tile.containerColor,
                        contentColor = tile.contentColor,
                        enabled = enabled,
                        testTag = tile.testTag,
                        tileHeight = tileHeight,
                        subtitle = when (tile.action) {
                            HomeTileAction.Sos -> when (sosState) {
                                is HomeViewModel.SosUiState.Sending -> stringResource(R.string.sos_sending)
                                is HomeViewModel.SosUiState.Sent -> stringResource(R.string.sos_sent_ack)
                                else -> null
                            }
                            HomeTileAction.LocationShare -> when (locationShareState) {
                                is HomeViewModel.LocationShareUiState.Sending ->
                                    stringResource(R.string.location_share_sending)
                                is HomeViewModel.LocationShareUiState.Sent ->
                                    stringResource(R.string.location_share_sent_ack)
                                else -> null
                            }
                            HomeTileAction.CallParentAudio,
                            HomeTileAction.CallParentVideo,
                            -> null
                            HomeTileAction.Messages -> null
                            HomeTileAction.WatchRemoved -> when (watchRemovedState) {
                                is HomeViewModel.WatchRemovedUiState.Sending ->
                                    stringResource(R.string.watch_removed_sending)
                                is HomeViewModel.WatchRemovedUiState.Sent ->
                                    stringResource(R.string.watch_removed_sent_ack)
                                else -> null
                            }
                            HomeTileAction.Logout -> null
                        },
                        onClick = {
                            when (tile.action) {
                                HomeTileAction.Sos -> {
                                    if (context.hasLocationPermission()) {
                                        onSosClick()
                                    } else {
                                        onRequestLocationPermission(onSosClick)
                                    }
                                }
                                HomeTileAction.LocationShare -> {
                                    if (context.hasLocationPermission()) {
                                        onLocationShareClick()
                                    } else {
                                        onRequestLocationPermission(onLocationShareClick)
                                    }
                                }
                                HomeTileAction.CallParentAudio -> onNotifyParentAudioCall()
                                HomeTileAction.CallParentVideo -> onNotifyParentVideoCall()
                                HomeTileAction.Messages -> onMessagesClick()
                                HomeTileAction.WatchRemoved -> onWatchRemovedClick()
                                HomeTileAction.Logout -> onLogout()
                            }
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeAppIconTile(
    label: String,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    enabled: Boolean,
    testTag: String,
    tileHeight: Dp,
    subtitle: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(tileHeight)
                .clip(RoundedCornerShape(16.dp))
                .then(WatchLikeMinTouch)
                .testTag(testTag)
                .clickable(enabled = enabled, onClick = onClick),
            colors = CardDefaults.cardColors(
                containerColor = if (enabled) containerColor else containerColor.copy(alpha = 0.5f),
                contentColor = if (enabled) contentColor else contentColor.copy(alpha = 0.7f),
            ),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth(),
        )
        if (subtitle != null) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
                maxLines = 1,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
