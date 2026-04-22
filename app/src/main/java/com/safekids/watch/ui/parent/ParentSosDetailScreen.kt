package com.safekids.watch.ui.parent

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.safekids.watch.R
import com.safekids.watch.data.model.SosEvent
import com.safekids.watch.ui.components.SafeKidsTopBar
import com.safekids.watch.ui.theme.WatchLikeMinTouch
import com.safekids.watch.ui.theme.watchContentMaxWidth
import com.safekids.watch.util.MapIntents

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParentSosDetailScreen(
    isLoading: Boolean,
    errorCode: String?,
    event: SosEvent?,
    formatTime: (millis: Long?) -> String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val errorMessage = when (errorCode) {
        "permission_denied" -> stringResource(R.string.error_permission)
        "network" -> stringResource(R.string.error_network)
        "not_found" -> stringResource(R.string.parent_sos_not_found)
        null -> null
        else -> stringResource(R.string.parent_sos_error_unknown)
    }

    if (errorCode != null && errorMessage != null) {
        AlertDialog(
            onDismissRequest = { onBack() },
            title = { Text(stringResource(R.string.error_dialog_title_sos)) },
            text = { Text(errorMessage) },
            confirmButton = {
                TextButton(onClick = onBack) {
                    Text(stringResource(R.string.error_dialog_ok))
                }
            },
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            SafeKidsTopBar(
                title = stringResource(R.string.parent_sos_detail_title),
                onBack = onBack,
            )
        },
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = watchContentMaxWidth(maxWidth))
                    .align(Alignment.TopCenter),
                verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.Top),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (isLoading) {
                    Text(text = stringResource(R.string.parent_loading), textAlign = TextAlign.Center)
                } else if (event == null) {
                    Text(text = stringResource(R.string.parent_sos_no_data), textAlign = TextAlign.Center)
                } else {
                    Text(text = stringResource(R.string.parent_sos_child_id, event.childId), textAlign = TextAlign.Center)
                    Text(text = stringResource(R.string.parent_sos_status, event.status ?: "—"), textAlign = TextAlign.Center)
                    Text(text = stringResource(R.string.parent_sos_device_time, formatTime(event.clientTimeMs)), textAlign = TextAlign.Center)
                    Text(text = stringResource(R.string.parent_sos_server_time, formatTime(event.createdAtMillis)), textAlign = TextAlign.Center)

                    if (event.lat != null && event.lng != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = stringResource(R.string.parent_sos_location, event.lat, event.lng),
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f),
                            )
                            IconButton(
                                onClick = {
                                    MapIntents.openInMaps(context, event.lat!!, event.lng!!)
                                },
                                modifier = Modifier.then(WatchLikeMinTouch),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.LocationOn,
                                    contentDescription = stringResource(R.string.action_open_in_maps),
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    } else {
                        Text(text = stringResource(R.string.parent_sos_location_unknown), textAlign = TextAlign.Center)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = onBack,
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(WatchLikeMinTouch),
                ) {
                    Text(stringResource(R.string.action_back))
                }
            }
        }
    }
}
