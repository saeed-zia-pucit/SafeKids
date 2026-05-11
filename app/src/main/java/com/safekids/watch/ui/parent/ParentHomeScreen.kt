package com.safekids.watch.ui.parent

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Watch
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.safekids.watch.R
import com.safekids.watch.data.model.ChildDeviceStatus
import com.safekids.watch.data.model.CallSessionFields
import com.safekids.watch.model.WatchCallRequest
import com.safekids.watch.ui.theme.WatchLikeMinTouch
import com.safekids.watch.ui.theme.isCompactWatch
import com.safekids.watch.ui.theme.watchContentMaxWidth

private const val LowBatteryThresholdPercent = 20

private data class ParentTile(
    val labelRes: Int,
    val icon: ImageVector,
    val action: ParentTileAction,
    val useErrorColors: Boolean,
    val badgeCount: Int,
)

private enum class ParentTileAction {
    Sos,
    Location,
    Messages,
    Watch,
    Geofence,
    AddChild,
    Logout,
}

@Composable
fun ParentHomeScreen(
    parentId: String,
    childDeviceStatus: Map<String, ChildDeviceStatus>,
    unreadSosCount: Int,
    unreadLocationCount: Int,
    unreadMessageCount: Int,
    unreadWatchCount: Int,
    unreadGeofenceCount: Int,
    isLoading: Boolean,
    onSosListClick: () -> Unit,
    onLocationListClick: () -> Unit,
    onMessageListClick: () -> Unit,
    onWatchListClick: () -> Unit,
    onGeofenceClick: () -> Unit,
    onAddChildClick: () -> Unit,
    onLogout: () -> Unit,
    pendingWatchCallRequest: WatchCallRequest?,
    onAcceptWatchCallRequest: (WatchCallRequest) -> Unit,
    onDeclineWatchCallRequest: (WatchCallRequest) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val sosUnread = unreadSosCount > 0
    val locUnread = unreadLocationCount > 0
    val msgUnread = unreadMessageCount > 0
    val watchUnread = unreadWatchCount > 0
    val geofenceUnread = unreadGeofenceCount > 0
    var showStatusDetail by remember { mutableStateOf(false) }

    val hasLowBattery = childDeviceStatus.values.any { status ->
        (status.batteryPercent ?: 100) < LowBatteryThresholdPercent
    }

    if (showStatusDetail) {
        AlertDialog(
            onDismissRequest = { showStatusDetail = false },
            title = { Text(stringResource(R.string.parent_device_status_detail_title)) },
            text = {
                if (childDeviceStatus.isEmpty()) {
                    Text(stringResource(R.string.parent_device_status_empty))
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        childDeviceStatus.entries
                            .sortedBy { it.key }
                            .forEach { (cid, st) ->
                                val pct = st.batteryPercent
                                val line = if (pct != null) {
                                    stringResource(R.string.parent_device_status_line, cid, pct)
                                } else {
                                    stringResource(R.string.parent_device_status_line_unknown, cid)
                                }
                                val low = pct != null && pct < LowBatteryThresholdPercent
                                Text(
                                    text = line,
                                    color = if (low) {
                                        MaterialTheme.colorScheme.error
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                            }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showStatusDetail = false }) {
                    Text(stringResource(R.string.error_dialog_ok))
                }
            },
        )
    }

    if (pendingWatchCallRequest != null) {
        val childId = pendingWatchCallRequest.childId
        val isVideo = pendingWatchCallRequest.type == CallSessionFields.TYPE_VIDEO
        AlertDialog(
            onDismissRequest = { onDeclineWatchCallRequest(pendingWatchCallRequest) },
            title = { Text(stringResource(R.string.incoming_call_title)) },
            text = {
                Text(
                    if (isVideo) {
                        stringResource(R.string.parent_incoming_watch_call_video, childId)
                    } else {
                        stringResource(R.string.parent_incoming_watch_call_audio, childId)
                    },
                )
            },
            confirmButton = {
                TextButton(onClick = { onAcceptWatchCallRequest(pendingWatchCallRequest) }) {
                    Text(stringResource(R.string.incoming_call_accept))
                }
            },
            dismissButton = {
                TextButton(onClick = { onDeclineWatchCallRequest(pendingWatchCallRequest) }) {
                    Text(stringResource(R.string.incoming_call_decline))
                }
            },
        )
    }

    val tiles = listOf(
        ParentTile(
            labelRes = R.string.tile_sos_parent,
            icon = Icons.Filled.Warning,
            action = ParentTileAction.Sos,
            useErrorColors = sosUnread,
            badgeCount = unreadSosCount,
        ),
        ParentTile(
            labelRes = R.string.tile_location_parent,
            icon = Icons.Filled.LocationOn,
            action = ParentTileAction.Location,
            useErrorColors = locUnread,
            badgeCount = unreadLocationCount,
        ),
        ParentTile(
            labelRes = R.string.tile_messages_parent,
            icon = Icons.AutoMirrored.Filled.Chat,
            action = ParentTileAction.Messages,
            useErrorColors = msgUnread,
            badgeCount = unreadMessageCount,
        ),
        ParentTile(
            labelRes = R.string.tile_watch_parent,
            icon = Icons.Filled.Watch,
            action = ParentTileAction.Watch,
            useErrorColors = watchUnread,
            badgeCount = unreadWatchCount,
        ),
        ParentTile(
            labelRes = R.string.tile_geofence_parent,
            icon = Icons.Filled.Map,
            action = ParentTileAction.Geofence,
            useErrorColors = geofenceUnread,
            badgeCount = unreadGeofenceCount,
        ),
        ParentTile(
            labelRes = R.string.parent_add_child,
            icon = Icons.Filled.Add,
            action = ParentTileAction.AddChild,
            useErrorColors = false,
            badgeCount = 0,
        ),
        ParentTile(
            labelRes = R.string.tile_logout,
            icon = Icons.Filled.Close,
            action = ParentTileAction.Logout,
            useErrorColors = false,
            badgeCount = 0,
        ),
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        val compactWatch = isCompactWatch(maxWidth)
        val columns = if (compactWatch) 1 else 2
        val tileHeight = if (compactWatch) 72.dp else 80.dp
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = watchContentMaxWidth(maxWidth))
                .align(Alignment.TopCenter),
        ) {
            Text(
                text = stringResource(R.string.parent_home_title),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = stringResource(R.string.parent_home_parent_id, parentId),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (isLoading) {
                Text(
                    text = stringResource(R.string.parent_loading),
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
            Spacer(modifier = Modifier.height(12.dp))

            ParentDeviceStatusCard(
                childDeviceStatus = childDeviceStatus,
                hasLowBattery = hasLowBattery,
                onClick = { showStatusDetail = true },
            )

            Spacer(modifier = Modifier.height(16.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(columns),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 16.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                items(tiles, key = { it.labelRes }) { tile ->
                    val containerColor = when {
                        tile.useErrorColors && tile.action == ParentTileAction.Sos ->
                            scheme.errorContainer
                        tile.useErrorColors && tile.action == ParentTileAction.Location ->
                            scheme.tertiaryContainer
                        tile.useErrorColors && tile.action == ParentTileAction.Messages ->
                            scheme.secondaryContainer
                        tile.useErrorColors && tile.action == ParentTileAction.Watch ->
                            scheme.errorContainer
                        tile.useErrorColors && tile.action == ParentTileAction.Geofence ->
                            scheme.tertiaryContainer
                        tile.action == ParentTileAction.Logout -> scheme.surfaceVariant
                        else -> scheme.primaryContainer
                    }
                    val contentColor = when {
                        tile.useErrorColors && tile.action == ParentTileAction.Sos ->
                            scheme.onErrorContainer
                        tile.useErrorColors && tile.action == ParentTileAction.Location ->
                            scheme.onTertiaryContainer
                        tile.useErrorColors && tile.action == ParentTileAction.Messages ->
                            scheme.onSecondaryContainer
                        tile.useErrorColors && tile.action == ParentTileAction.Watch ->
                            scheme.onErrorContainer
                        tile.useErrorColors && tile.action == ParentTileAction.Geofence ->
                            scheme.onTertiaryContainer
                        tile.action == ParentTileAction.Logout -> scheme.onSurfaceVariant
                        else -> scheme.onPrimaryContainer
                    }
                    ParentAppIconTile(
                        label = stringResource(tile.labelRes),
                        icon = tile.icon,
                        containerColor = containerColor,
                        contentColor = contentColor,
                        badgeCount = tile.badgeCount,
                        tileHeight = tileHeight,
                        onClick = {
                            when (tile.action) {
                                ParentTileAction.Sos -> onSosListClick()
                                ParentTileAction.Location -> onLocationListClick()
                                ParentTileAction.Messages -> onMessageListClick()
                                ParentTileAction.Watch -> onWatchListClick()
                                ParentTileAction.Geofence -> onGeofenceClick()
                                ParentTileAction.AddChild -> onAddChildClick()
                                ParentTileAction.Logout -> onLogout()
                            }
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun ParentDeviceStatusCard(
    childDeviceStatus: Map<String, ChildDeviceStatus>,
    hasLowBattery: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val context = LocalContext.current
    val summary = remember(childDeviceStatus) {
        when {
            childDeviceStatus.isEmpty() -> context.getString(R.string.parent_device_status_empty)
            else -> {
                childDeviceStatus.entries
                    .sortedBy { it.key }
                    .joinToString(separator = "\n") { (cid, st) ->
                        val pct = st.batteryPercent
                        if (pct != null) {
                            context.getString(R.string.parent_device_status_line, cid, pct)
                        } else {
                            context.getString(R.string.parent_device_status_line_unknown, cid)
                        }
                    }
            }
        }
    }
    Card(
        modifier = modifier
            .fillMaxWidth()
            .then(WatchLikeMinTouch)
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = if (hasLowBattery) {
                scheme.errorContainer.copy(alpha = 0.9f)
            } else {
                scheme.primaryContainer.copy(alpha = 0.85f)
            },
            contentColor = if (hasLowBattery) scheme.onErrorContainer else scheme.onPrimaryContainer,
        ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Filled.BatteryChargingFull,
                contentDescription = null,
                modifier = Modifier.size(36.dp),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.parent_device_status_title),
                    style = MaterialTheme.typography.titleSmall,
                )
                Text(
                    text = stringResource(R.string.parent_device_status_subtitle),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (hasLowBattery) {
                        scheme.onErrorContainer.copy(alpha = 0.95f)
                    } else {
                        scheme.onPrimaryContainer.copy(alpha = 0.85f)
                    },
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = summary,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun ParentAppIconTile(
    label: String,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    badgeCount: Int,
    tileHeight: androidx.compose.ui.unit.Dp,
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
                .clickable(onClick = onClick),
            colors = CardDefaults.cardColors(
                containerColor = containerColor,
                contentColor = contentColor,
            ),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (badgeCount > 0) {
                    BadgedBox(
                        badge = {
                            Badge { Text(badgeCount.coerceAtMost(99).toString()) }
                        },
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = label,
                            modifier = Modifier.size(32.dp),
                        )
                    }
                } else {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        modifier = Modifier.size(32.dp),
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
