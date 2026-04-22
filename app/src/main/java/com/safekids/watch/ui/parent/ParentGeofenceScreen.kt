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
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.safekids.watch.R
import com.safekids.watch.data.model.GeofenceExitEvent
import com.safekids.watch.data.model.GeofenceZone
import com.safekids.watch.data.model.ParentChildInfo
import com.safekids.watch.ui.components.SafeKidsTopBar
import com.safekids.watch.ui.theme.WatchLikeMinTouch
import com.safekids.watch.ui.theme.watchContentMaxWidth
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParentGeofenceScreen(
    zones: List<GeofenceZone>,
    events: List<GeofenceExitEvent>,
    children: List<ParentChildInfo>,
    isLoading: Boolean,
    addError: String?,
    showAddZoneDialog: Boolean,
    addZoneChildId: String,
    addZoneName: String,
    addZoneLatText: String,
    addZoneLngText: String,
    addZoneRadiusText: String,
    onOpenAddZoneDialog: () -> Unit,
    onDismissAddZoneDialog: () -> Unit,
    onSetAddZoneChildId: (String) -> Unit,
    onSetAddZoneName: (String) -> Unit,
    onSetAddZoneLatText: (String) -> Unit,
    onSetAddZoneLngText: (String) -> Unit,
    onSetAddZoneRadiusText: (String) -> Unit,
    onSubmitAddZone: () -> Unit,
    onNavigateToMapPicker: () -> Unit,
    onDismissAddError: () -> Unit,
    onDeleteZone: (String) -> Unit,
    onEventRowClick: (String) -> Unit,
    onDeleteEvent: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var pendingDeleteId by remember { mutableStateOf<String?>(null) }

    ParentListDeleteConfirmDialog(
        pendingEventId = pendingDeleteId,
        onDismiss = { pendingDeleteId = null },
        onConfirmDelete = onDeleteEvent,
    )

    if (addError != null) {
        AlertDialog(
            onDismissRequest = onDismissAddError,
            title = { Text(stringResource(R.string.parent_geofence_add_error_title)) },
            text = { Text(stringResource(R.string.parent_geofence_add_error_body)) },
            confirmButton = {
                TextButton(onClick = onDismissAddError) {
                    Text(stringResource(R.string.error_dialog_ok))
                }
            },
        )
    }

    if (showAddZoneDialog) {
        ParentGeofenceAddZoneDialog(
            children = children,
            childId = addZoneChildId,
            name = addZoneName,
            latText = addZoneLatText,
            lngText = addZoneLngText,
            radiusText = addZoneRadiusText,
            onChildIdChange = onSetAddZoneChildId,
            onNameChange = onSetAddZoneName,
            onLatChange = onSetAddZoneLatText,
            onLngChange = onSetAddZoneLngText,
            onRadiusChange = onSetAddZoneRadiusText,
            onDismiss = onDismissAddZoneDialog,
            onConfirm = onSubmitAddZone,
            onPickOnMap = {
                onDismissAddZoneDialog()
                onNavigateToMapPicker()
            },
        )
    }

    val timeFmt = remember {
        SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            SafeKidsTopBar(
                title = stringResource(R.string.parent_geofence_title),
                onBack = onBack,
            )
        },
        floatingActionButton = {
            if (selectedTab == 0) {
                FloatingActionButton(onClick = onOpenAddZoneDialog) {
                    Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.parent_geofence_add_zone))
                }
            }
        },
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = watchContentMaxWidth(maxWidth))
                    .align(Alignment.TopCenter),
            ) {
                TabRow(selectedTabIndex = selectedTab) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text(stringResource(R.string.parent_geofence_tab_zones)) },
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text(stringResource(R.string.parent_geofence_tab_alerts)) },
                    )
                }
                when (selectedTab) {
                    0 -> {
                        when {
                            isLoading -> Text(
                                stringResource(R.string.parent_loading),
                                modifier = Modifier.padding(16.dp),
                            )
                            zones.isEmpty() -> Text(
                                stringResource(R.string.parent_geofence_no_zones),
                                modifier = Modifier.padding(16.dp),
                            )
                            else -> LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                items(zones, key = { it.zoneId }) { zone ->
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = CardDefaults.cardColors(
                                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                        ),
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = zone.name.ifBlank { zone.zoneId },
                                                    style = MaterialTheme.typography.titleSmall,
                                                )
                                                Text(
                                                    text = stringResource(
                                                        R.string.parent_geofence_zone_line_child,
                                                        zone.childId,
                                                    ),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                                Text(
                                                    text = stringResource(
                                                        R.string.parent_geofence_zone_line_geo,
                                                        zone.lat,
                                                        zone.lng,
                                                        zone.radiusM,
                                                    ),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                            }
                                            IconButton(onClick = { onDeleteZone(zone.zoneId) }) {
                                                Icon(
                                                    Icons.Filled.Delete,
                                                    contentDescription = stringResource(R.string.parent_list_event_delete_cd),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    1 -> {
                        when {
                            events.isEmpty() -> Text(
                                stringResource(R.string.parent_geofence_no_events),
                                modifier = Modifier.padding(16.dp),
                            )
                            else -> LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                items(events, key = { it.eventId }) { event ->
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (!event.parentRead) {
                                                MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f)
                                            } else {
                                                MaterialTheme.colorScheme.surfaceVariant
                                            },
                                        ),
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Column(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .then(WatchLikeMinTouch)
                                                    .clickable { onEventRowClick(event.eventId) }
                                                    .padding(12.dp),
                                            ) {
                                                Text(
                                                    text = stringResource(
                                                        R.string.parent_geofence_event_title,
                                                        event.childId,
                                                        event.zoneName ?: event.zoneId,
                                                    ),
                                                    style = MaterialTheme.typography.titleSmall,
                                                )
                                                Text(
                                                    text = event.createdAtMillis?.let { timeFmt.format(Date(it)) } ?: "—",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                                if (!event.parentRead) {
                                                    Text(
                                                        text = stringResource(R.string.parent_list_unread),
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color = MaterialTheme.colorScheme.error,
                                                    )
                                                }
                                            }
                                            IconButton(onClick = { pendingDeleteId = event.eventId }) {
                                                Icon(
                                                    Icons.Filled.Delete,
                                                    contentDescription = stringResource(R.string.parent_list_event_delete_cd),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ParentGeofenceAddZoneDialog(
    children: List<ParentChildInfo>,
    childId: String,
    name: String,
    latText: String,
    lngText: String,
    radiusText: String,
    onChildIdChange: (String) -> Unit,
    onNameChange: (String) -> Unit,
    onLatChange: (String) -> Unit,
    onLngChange: (String) -> Unit,
    onRadiusChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    onPickOnMap: () -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.parent_geofence_add_zone)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (children.isEmpty()) {
                    Text(stringResource(R.string.parent_geofence_no_children))
                } else {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = childId,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text(stringResource(R.string.parent_geofence_child)) },
                            trailingIcon = {
                                TextButton(onClick = { expanded = !expanded }) {
                                    Text("▼")
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { expanded = true },
                        )
                        DropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false },
                            modifier = Modifier.wrapContentWidth(),
                        ) {
                            children.forEach { c ->
                                DropdownMenuItem(
                                    text = { Text(c.childId) },
                                    onClick = {
                                        onChildIdChange(c.childId)
                                        expanded = false
                                    },
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = name,
                        onValueChange = onNameChange,
                        label = { Text(stringResource(R.string.parent_geofence_zone_name)) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                    )
                    TextButton(
                        onClick = onPickOnMap,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(stringResource(R.string.parent_geofence_pick_on_map))
                    }
                    OutlinedTextField(
                        value = latText,
                        onValueChange = onLatChange,
                        label = { Text(stringResource(R.string.parent_geofence_lat)) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = lngText,
                        onValueChange = onLngChange,
                        label = { Text(stringResource(R.string.parent_geofence_lng)) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = radiusText,
                        onValueChange = onRadiusChange,
                        label = { Text(stringResource(R.string.parent_geofence_radius_hint)) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.parent_geofence_radius_help),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                enabled = children.isNotEmpty() &&
                    latText.toDoubleOrNull() != null &&
                    lngText.toDoubleOrNull() != null,
            ) {
                Text(stringResource(R.string.parent_child_add))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.parent_child_delete_confirm_no))
            }
        },
    )
}
