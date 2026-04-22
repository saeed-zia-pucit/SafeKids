package com.safekids.watch.ui.parent

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberMarkerState
import com.safekids.watch.R
import com.safekids.watch.ui.components.SafeKidsTopBar
import com.safekids.watch.ui.theme.watchContentMaxWidth

private const val DEFAULT_LAT = 24.7136
private const val DEFAULT_LNG = 46.6753
private const val DEFAULT_ZOOM = 14f

@Composable
fun GeofenceMapPickerScreen(
    initialLat: Double?,
    initialLng: Double?,
    onConfirm: (lat: Double, lng: Double) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val startLat = initialLat ?: DEFAULT_LAT
    val startLng = initialLng ?: DEFAULT_LNG
    val start = remember(initialLat, initialLng) { LatLng(startLat, startLng) }

    val markerState = rememberMarkerState(position = start)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(start, DEFAULT_ZOOM)
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            SafeKidsTopBar(
                title = stringResource(R.string.parent_geofence_map_title),
                onBack = onBack,
            )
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
                    .align(androidx.compose.ui.Alignment.TopCenter),
            ) {
                Text(
                    text = stringResource(R.string.parent_geofence_map_help),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                )
                Box(modifier = Modifier.weight(1f)) {
                    GoogleMap(
                        modifier = Modifier.fillMaxSize(),
                        cameraPositionState = cameraPositionState,
                        onMapClick = { latLng -> markerState.position = latLng },
                    ) {
                        Marker(
                            state = markerState,
                            draggable = true,
                            title = stringResource(R.string.parent_geofence_map_pin_title),
                        )
                    }
                }
                Button(
                    onClick = {
                        val p = markerState.position
                        onConfirm(p.latitude, p.longitude)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                ) {
                    Text(stringResource(R.string.parent_geofence_map_use_location))
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(
                        R.string.parent_geofence_map_coords,
                        markerState.position.latitude,
                        markerState.position.longitude,
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                        .padding(bottom = 16.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
