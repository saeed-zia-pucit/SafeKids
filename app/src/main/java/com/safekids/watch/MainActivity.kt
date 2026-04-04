package com.safekids.watch

import android.Manifest
import android.app.Application
import android.os.Build
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import com.safekids.watch.data.session.ParentSession
import com.safekids.watch.ui.home.ChildPredefinedMessagesScreen
import com.safekids.watch.ui.home.HomeScreen
import com.safekids.watch.ui.home.HomeViewModel
import com.safekids.watch.ui.navigation.NavIntentExtras
import com.safekids.watch.ui.navigation.Routes
import com.safekids.watch.ui.parent.AddChildScreen
import com.safekids.watch.ui.parent.AddChildViewModel
import com.safekids.watch.ui.parent.ParentHomeScreen
import com.safekids.watch.ui.parent.ParentHomeViewModel
import com.safekids.watch.ui.parent.ParentLocationDetailScreen
import com.safekids.watch.ui.parent.ParentLocationDetailViewModel
import com.safekids.watch.ui.parent.ParentLocationListScreen
import com.safekids.watch.ui.parent.ParentLocationListViewModel
import com.safekids.watch.ui.parent.ParentMessageListScreen
import com.safekids.watch.ui.parent.ParentMessageListViewModel
import com.safekids.watch.ui.parent.ParentLoginScreen
import com.safekids.watch.ui.parent.ParentLoginViewModel
import com.safekids.watch.ui.parent.ParentSosDetailScreen
import com.safekids.watch.ui.parent.ParentSosDetailViewModel
import com.safekids.watch.ui.parent.ParentSosListScreen
import com.safekids.watch.ui.parent.ParentSosListViewModel
import com.safekids.watch.ui.parent.GeofenceMapPickerScreen
import com.safekids.watch.ui.parent.ParentGeofenceScreen
import com.safekids.watch.ui.parent.ParentGeofenceViewModel
import com.safekids.watch.ui.parent.ParentWatchListScreen
import com.safekids.watch.ui.parent.ParentWatchListViewModel
import com.safekids.watch.ui.pairing.PairingScreen
import com.safekids.watch.ui.pairing.PairingViewModel
import com.safekids.watch.ui.role.RoleSelectScreen
import com.safekids.watch.ui.theme.SafeKidsTheme

class MainActivity : ComponentActivity() {

    private val _intentState = MutableStateFlow<Intent?>(null)
    val intentState: StateFlow<Intent?> = _intentState.asStateFlow()

    /** Runs after the system location permission dialog finishes (allow or deny). */
    private var afterLocationPermission: (() -> Unit)? = null

    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) {
        afterLocationPermission?.invoke()
        afterLocationPermission = null
    }

    fun consumeNavIntent() {
        val i = Intent(intent)
        i.removeExtra(NavIntentExtras.NAV_DEST)
        i.removeExtra(NavIntentExtras.EVENT_ID)
        setIntent(i)
        _intentState.value = i
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _intentState.value = intent
        setContent {
            SafeKidsTheme {
                val navController = rememberNavController()
                val scope = rememberCoroutineScope()

                val childSession by AppGraph.sessionStore.session.collectAsStateWithLifecycle(
                    initialValue = null,
                )
                val parentSession by AppGraph.parentSessionStore.session.collectAsStateWithLifecycle(
                    initialValue = null,
                )

                val intentState by this@MainActivity.intentState.collectAsStateWithLifecycle()

                LaunchedEffect(childSession?.childId, parentSession?.parentId) {
                    when {
                        parentSession != null -> {
                            navController.navigate(Routes.ParentHome) {
                                launchSingleTop = true
                                popUpTo(Routes.RoleSelect) { inclusive = true }
                            }
                        }
                        childSession != null -> {
                            navController.navigate(Routes.ChildHome) {
                                launchSingleTop = true
                                popUpTo(Routes.RoleSelect) { inclusive = true }
                            }
                        }
                        else -> {
                            navController.navigate(Routes.RoleSelect) {
                                launchSingleTop = true
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    }
                }

                LaunchedEffect(intentState, parentSession?.parentId, childSession?.childId) {
                    val currentIntent = intentState ?: return@LaunchedEffect
                    val dest = currentIntent.getStringExtra(NavIntentExtras.NAV_DEST)
                    if (dest != null && childSession != null) {
                        consumeNavIntent()
                        return@LaunchedEffect
                    }
                    if (parentSession == null || dest.isNullOrBlank()) return@LaunchedEffect
                    val eventId = currentIntent.getStringExtra(NavIntentExtras.EVENT_ID).orEmpty()
                    when (dest) {
                        NavIntentExtras.PARENT_SOS_LIST -> {
                            navController.navigate(Routes.ParentSosList) {
                                launchSingleTop = true
                            }
                            consumeNavIntent()
                        }
                        NavIntentExtras.PARENT_SOS_DETAIL -> {
                            if (eventId.isNotBlank()) {
                                navController.navigate("parent_sos_detail/$eventId") {
                                    launchSingleTop = true
                                }
                                consumeNavIntent()
                            }
                        }
                        NavIntentExtras.PARENT_LOCATION_LIST -> {
                            navController.navigate(Routes.ParentLocationList) {
                                launchSingleTop = true
                            }
                            consumeNavIntent()
                        }
                        NavIntentExtras.PARENT_LOCATION_DETAIL -> {
                            if (eventId.isNotBlank()) {
                                navController.navigate("parent_location_detail/$eventId") {
                                    launchSingleTop = true
                                }
                                consumeNavIntent()
                            }
                        }
                        NavIntentExtras.PARENT_MESSAGE_LIST -> {
                            navController.navigate(Routes.ParentMessageList) {
                                launchSingleTop = true
                            }
                            consumeNavIntent()
                        }
                        NavIntentExtras.PARENT_WATCH_LIST -> {
                            navController.navigate(Routes.ParentWatchList) {
                                launchSingleTop = true
                            }
                            consumeNavIntent()
                        }
                        NavIntentExtras.PARENT_GEOFENCE -> {
                            navController.navigate(Routes.ParentGeofence) {
                                launchSingleTop = true
                            }
                            consumeNavIntent()
                        }
                    }
                }

                Surface(modifier = Modifier.fillMaxSize()) {
                    NavHost(
                        navController = navController,
                        startDestination = Routes.RoleSelect,
                    ) {
                        composable(Routes.RoleSelect) {
                            RoleSelectScreen(
                                onChooseChild = {
                                    navController.navigate(Routes.Pairing) {
                                        launchSingleTop = true
                                    }
                                },
                                onChooseParent = {
                                    navController.navigate(Routes.ParentLogin) {
                                        launchSingleTop = true
                                    }
                                },
                            )
                        }

                        composable(Routes.Pairing) {
                            val vm: PairingViewModel = viewModel(
                                factory = PairingViewModel.Factory(
                                    AppGraph.sessionStore,
                                    AppGraph.firebase,
                                ),
                            )
                            PairingScreen(
                                childIdInput = vm.childIdInput,
                                isLoading = vm.isLoading,
                                errorCode = vm.errorCode,
                                onChildIdChange = vm::onChildIdChange,
                                onContinue = { vm.submit { } },
                                onDismissError = vm::dismissError,
                            )
                        }

                        composable(Routes.ChildHome) {
                            val s = childSession
                            if (s == null) {
                                LaunchedEffect(Unit) {
                                    navController.navigate(Routes.RoleSelect) {
                                        popUpTo(Routes.ChildHome) { inclusive = true }
                                    }
                                }
                                return@composable
                            }
                            val appCtx = LocalContext.current.applicationContext as Application
                            val backgroundLocationLauncher = rememberLauncherForActivityResult(
                                ActivityResultContracts.RequestPermission(),
                            ) { }
                            LaunchedEffect(s.childId) {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                                    val ctx = appCtx
                                    if (ContextCompat.checkSelfPermission(
                                            ctx,
                                            Manifest.permission.ACCESS_FINE_LOCATION,
                                        ) == PackageManager.PERMISSION_GRANTED &&
                                        ContextCompat.checkSelfPermission(
                                            ctx,
                                            Manifest.permission.ACCESS_BACKGROUND_LOCATION,
                                        ) != PackageManager.PERMISSION_GRANTED
                                    ) {
                                        backgroundLocationLauncher.launch(
                                            Manifest.permission.ACCESS_BACKGROUND_LOCATION,
                                        )
                                    }
                                }
                            }
                            val vm: HomeViewModel = viewModel(
                                key = s.childId,
                                factory = HomeViewModel.Factory(
                                    appCtx,
                                    s,
                                    AppGraph.firebase,
                                    AppGraph.locationHelper,
                                ),
                            )
                            HomeScreen(
                                session = s,
                                sosState = vm.sosState,
                                sosErrorCode = vm.sosErrorCode,
                                locationShareState = vm.locationShareState,
                                locationErrorCode = vm.locationErrorCode,
                                watchRemovedState = vm.watchRemovedState,
                                watchRemovedErrorCode = vm.watchRemovedErrorCode,
                                onSosClick = { vm.sendSos() },
                                onLocationShareClick = { vm.sendLocationShare() },
                                onRequestLocationPermission = { then ->
                                    afterLocationPermission = then
                                    locationPermissionLauncher.launch(
                                        arrayOf(
                                            Manifest.permission.ACCESS_FINE_LOCATION,
                                            Manifest.permission.ACCESS_COARSE_LOCATION,
                                        ),
                                    )
                                },
                                onDismissSosError = vm::dismissSosError,
                                onDismissLocationError = vm::dismissLocationError,
                                onWatchRemovedClick = { vm.sendWatchRemoved() },
                                onDismissWatchRemovedError = vm::dismissWatchRemovedError,
                                onMessagesClick = {
                                    navController.navigate(Routes.ChildPredefinedMessages)
                                },
                                onLogout = {
                                    scope.launch { AppGraph.sessionStore.clearSession() }
                                },
                                onSyncBattery = vm::syncBatteryToParent,
                            )
                        }

                        composable(Routes.ChildPredefinedMessages) {
                            val s = childSession
                            if (s == null) {
                                LaunchedEffect(Unit) {
                                    navController.navigate(Routes.RoleSelect) {
                                        popUpTo(Routes.ChildPredefinedMessages) { inclusive = true }
                                    }
                                }
                                return@composable
                            }
                            val parentEntry = remember(s.childId) {
                                navController.getBackStackEntry(Routes.ChildHome)
                            }
                            val appCtx = LocalContext.current.applicationContext as Application
                            val vm: HomeViewModel = viewModel(
                                viewModelStoreOwner = parentEntry,
                                key = s.childId,
                                factory = HomeViewModel.Factory(
                                    appCtx,
                                    s,
                                    AppGraph.firebase,
                                    AppGraph.locationHelper,
                                ),
                            )
                            ChildPredefinedMessagesScreen(
                                messageState = vm.messageState,
                                messageErrorCode = vm.messageErrorCode,
                                onSend = { key -> vm.sendPredefinedMessage(key) },
                                onDismissError = vm::dismissMessageError,
                                onBack = { navController.popBackStack() },
                            )
                        }

                        composable(Routes.ParentLogin) {
                            val vm: ParentLoginViewModel = viewModel(
                                factory = ParentLoginViewModel.Factory(
                                    AppGraph.parentSessionStore,
                                    AppGraph.parentFirebase,
                                ),
                            )
                            ParentLoginScreen(
                                parentIdInput = vm.parentIdInput,
                                isLoading = vm.isLoading,
                                errorCode = vm.errorCode,
                                onParentIdChange = vm::onParentIdChange,
                                onContinue = { vm.submit { } },
                                onDismissError = vm::dismissError,
                            )
                        }

                        composable(Routes.ParentHome) {
                            val s: ParentSession? = parentSession
                            if (s == null) {
                                LaunchedEffect(Unit) {
                                    navController.navigate(Routes.RoleSelect) {
                                        popUpTo(Routes.ParentHome) { inclusive = true }
                                    }
                                }
                                return@composable
                            }
                            val app = LocalContext.current.applicationContext as Application
                            val notificationPermissionLauncher = rememberLauncherForActivityResult(
                                ActivityResultContracts.RequestPermission(),
                            ) { }

                            var askedNotifications by remember { mutableStateOf(false) }
                            LaunchedEffect(askedNotifications) {
                                if (askedNotifications) return@LaunchedEffect
                                askedNotifications = true
                                if (Build.VERSION.SDK_INT >= 33) {
                                    val ctx = app
                                    if (ContextCompat.checkSelfPermission(
                                            ctx,
                                            Manifest.permission.POST_NOTIFICATIONS,
                                        ) != PackageManager.PERMISSION_GRANTED
                                    ) {
                                        notificationPermissionLauncher.launch(
                                            Manifest.permission.POST_NOTIFICATIONS,
                                        )
                                    }
                                }
                            }

                            val vm: ParentHomeViewModel = viewModel(
                                factory = ParentHomeViewModel.Factory(
                                    app,
                                    s.parentId,
                                    AppGraph.parentFirebase,
                                    AppGraph.seenAlertIdsStore,
                                ),
                            )
                            ParentHomeScreen(
                                parentId = s.parentId,
                                childDeviceStatus = vm.childDeviceStatus,
                                unreadSosCount = vm.unreadSosCount,
                                unreadLocationCount = vm.unreadLocationCount,
                                unreadMessageCount = vm.unreadMessageCount,
                                unreadWatchCount = vm.unreadWatchCount,
                                unreadGeofenceCount = vm.unreadGeofenceCount,
                                isLoading = vm.isLoading,
                                onSosListClick = {
                                    navController.navigate(Routes.ParentSosList)
                                },
                                onLocationListClick = {
                                    navController.navigate(Routes.ParentLocationList)
                                },
                                onMessageListClick = {
                                    navController.navigate(Routes.ParentMessageList)
                                },
                                onWatchListClick = {
                                    navController.navigate(Routes.ParentWatchList)
                                },
                                onGeofenceClick = {
                                    navController.navigate(Routes.ParentGeofence)
                                },
                                onAddChildClick = {
                                    navController.navigate(Routes.ParentAddChild)
                                },
                                onLogout = {
                                    scope.launch { AppGraph.parentSessionStore.clearSession() }
                                },
                            )
                        }

                        composable(Routes.ParentAddChild) {
                            val s: ParentSession? = parentSession
                            if (s == null) {
                                LaunchedEffect(Unit) {
                                    navController.navigate(Routes.RoleSelect) {
                                        popUpTo(Routes.ParentAddChild) { inclusive = true }
                                    }
                                }
                                return@composable
                            }
                            val vm: AddChildViewModel = viewModel(
                                factory = AddChildViewModel.Factory(
                                    s.parentId,
                                    AppGraph.parentFirebase,
                                ),
                            )
                            AddChildScreen(
                                children = vm.children,
                                childIdInput = vm.childIdInput,
                                isLoading = vm.isLoading,
                                isDeletingId = vm.isDeletingId,
                                errorCode = vm.errorCode,
                                deleteErrorCode = vm.deleteErrorCode,
                                onChildIdChange = vm::onChildIdChange,
                                onSubmitAdd = { vm.submit { } },
                                onDismissError = vm::dismissError,
                                onDismissDeleteError = vm::dismissDeleteError,
                                onDeleteChild = { id -> vm.deleteChild(id) { } },
                                onBack = { navController.popBackStack() },
                            )
                        }

                        composable(Routes.ParentGeofence) {
                            val s: ParentSession? = parentSession
                            if (s == null) {
                                LaunchedEffect(Unit) {
                                    navController.navigate(Routes.RoleSelect) {
                                        popUpTo(Routes.ParentGeofence) { inclusive = true }
                                    }
                                }
                                return@composable
                            }
                            val vm: ParentGeofenceViewModel = viewModel(
                                factory = ParentGeofenceViewModel.Factory(
                                    s.parentId,
                                    AppGraph.parentFirebase,
                                ),
                            )
                            ParentGeofenceScreen(
                                zones = vm.zones,
                                events = vm.events,
                                children = vm.children,
                                isLoading = vm.isLoading,
                                addError = vm.addError,
                                showAddZoneDialog = vm.showAddZoneDialog,
                                addZoneChildId = vm.addZoneChildId,
                                addZoneName = vm.addZoneName,
                                addZoneLatText = vm.addZoneLatText,
                                addZoneLngText = vm.addZoneLngText,
                                addZoneRadiusText = vm.addZoneRadiusText,
                                onOpenAddZoneDialog = vm::openAddZoneDialog,
                                onDismissAddZoneDialog = vm::dismissAddZoneDialog,
                                onSetAddZoneChildId = vm::updateAddZoneChildId,
                                onSetAddZoneName = vm::updateAddZoneName,
                                onSetAddZoneLatText = vm::updateAddZoneLatText,
                                onSetAddZoneLngText = vm::updateAddZoneLngText,
                                onSetAddZoneRadiusText = vm::updateAddZoneRadiusText,
                                onSubmitAddZone = vm::submitAddZoneFromForm,
                                onNavigateToMapPicker = {
                                    navController.navigate(Routes.ParentGeofenceMap)
                                },
                                onDismissAddError = vm::dismissAddError,
                                onDeleteZone = vm::deleteZone,
                                onEventRowClick = { id -> vm.markEventRead(id) },
                                onDeleteEvent = vm::deleteEvent,
                                onBack = { navController.popBackStack() },
                            )
                        }

                        composable(Routes.ParentGeofenceMap) {
                            val s: ParentSession? = parentSession
                            if (s == null) {
                                LaunchedEffect(Unit) {
                                    navController.navigate(Routes.RoleSelect) {
                                        popUpTo(Routes.ParentGeofenceMap) { inclusive = true }
                                    }
                                }
                                return@composable
                            }
                            val parentEntry = remember(navController) {
                                navController.getBackStackEntry(Routes.ParentGeofence)
                            }
                            val vm: ParentGeofenceViewModel = viewModel(
                                viewModelStoreOwner = parentEntry,
                                factory = ParentGeofenceViewModel.Factory(
                                    s.parentId,
                                    AppGraph.parentFirebase,
                                ),
                            )
                            GeofenceMapPickerScreen(
                                initialLat = vm.addZoneLatText.toDoubleOrNull(),
                                initialLng = vm.addZoneLngText.toDoubleOrNull(),
                                onConfirm = { lat, lng ->
                                    vm.applyMapLocation(lat, lng)
                                    vm.openAddZoneDialog()
                                    navController.popBackStack()
                                },
                                onBack = { navController.popBackStack() },
                            )
                        }

                        composable(Routes.ParentSosList) {
                            val s: ParentSession? = parentSession
                            if (s == null) {
                                LaunchedEffect(Unit) {
                                    navController.navigate(Routes.RoleSelect) {
                                        popUpTo(Routes.ParentSosList) { inclusive = true }
                                    }
                                }
                                return@composable
                            }
                            val vm: ParentSosListViewModel = viewModel(
                                factory = ParentSosListViewModel.Factory(
                                    s.parentId,
                                    AppGraph.parentFirebase,
                                ),
                            )
                            ParentSosListScreen(
                                events = vm.events,
                                isLoading = vm.isLoading,
                                onEventClick = { id ->
                                    navController.navigate("parent_sos_detail/$id")
                                },
                                onDeleteEvent = vm::deleteEvent,
                                onBack = { navController.popBackStack() },
                            )
                        }

                        composable(Routes.ParentLocationList) {
                            val s: ParentSession? = parentSession
                            if (s == null) {
                                LaunchedEffect(Unit) {
                                    navController.navigate(Routes.RoleSelect) {
                                        popUpTo(Routes.ParentLocationList) { inclusive = true }
                                    }
                                }
                                return@composable
                            }
                            val vm: ParentLocationListViewModel = viewModel(
                                factory = ParentLocationListViewModel.Factory(
                                    s.parentId,
                                    AppGraph.parentFirebase,
                                ),
                            )
                            ParentLocationListScreen(
                                events = vm.events,
                                isLoading = vm.isLoading,
                                onEventClick = { id ->
                                    navController.navigate("parent_location_detail/$id")
                                },
                                onDeleteEvent = vm::deleteEvent,
                                onBack = { navController.popBackStack() },
                            )
                        }

                        composable(Routes.ParentWatchList) {
                            val s: ParentSession? = parentSession
                            if (s == null) {
                                LaunchedEffect(Unit) {
                                    navController.navigate(Routes.RoleSelect) {
                                        popUpTo(Routes.ParentWatchList) { inclusive = true }
                                    }
                                }
                                return@composable
                            }
                            val vm: ParentWatchListViewModel = viewModel(
                                factory = ParentWatchListViewModel.Factory(
                                    s.parentId,
                                    AppGraph.parentFirebase,
                                ),
                            )
                            ParentWatchListScreen(
                                events = vm.events,
                                isLoading = vm.isLoading,
                                onRowClick = { id -> vm.markRead(id) },
                                onDeleteEvent = vm::deleteEvent,
                                onBack = { navController.popBackStack() },
                            )
                        }

                        composable(Routes.ParentMessageList) {
                            val s: ParentSession? = parentSession
                            if (s == null) {
                                LaunchedEffect(Unit) {
                                    navController.navigate(Routes.RoleSelect) {
                                        popUpTo(Routes.ParentMessageList) { inclusive = true }
                                    }
                                }
                                return@composable
                            }
                            val vm: ParentMessageListViewModel = viewModel(
                                factory = ParentMessageListViewModel.Factory(
                                    s.parentId,
                                    AppGraph.parentFirebase,
                                ),
                            )
                            ParentMessageListScreen(
                                events = vm.events,
                                isLoading = vm.isLoading,
                                onRowClick = { id -> vm.markRead(id) },
                                onDeleteEvent = vm::deleteEvent,
                                onBack = { navController.popBackStack() },
                            )
                        }

                        composable(
                            route = Routes.ParentSosDetail,
                            arguments = listOf(
                                navArgument("eventId") { type = NavType.StringType },
                            ),
                        ) { backStackEntry ->
                            val s: ParentSession? = parentSession
                            val eventId = backStackEntry.arguments?.getString("eventId")
                            if (s == null || eventId == null) {
                                LaunchedEffect(Unit) {
                                    navController.navigate(Routes.RoleSelect) {
                                        popUpTo(Routes.ParentSosDetail) { inclusive = true }
                                    }
                                }
                                return@composable
                            }

                            val vm: ParentSosDetailViewModel = viewModel(
                                factory = ParentSosDetailViewModel.Factory(
                                    s.parentId,
                                    eventId,
                                    AppGraph.parentFirebase,
                                ),
                            )
                            ParentSosDetailScreen(
                                isLoading = vm.isLoading,
                                errorCode = vm.errorCode,
                                event = vm.event,
                                formatTime = vm::formatTime,
                                onBack = { navController.popBackStack() },
                            )
                        }

                        composable(
                            route = Routes.ParentLocationDetail,
                            arguments = listOf(
                                navArgument("eventId") { type = NavType.StringType },
                            ),
                        ) { backStackEntry ->
                            val s: ParentSession? = parentSession
                            val eventId = backStackEntry.arguments?.getString("eventId")
                            if (s == null || eventId == null) {
                                LaunchedEffect(Unit) {
                                    navController.navigate(Routes.RoleSelect) {
                                        popUpTo(Routes.ParentLocationDetail) { inclusive = true }
                                    }
                                }
                                return@composable
                            }

                            val vm: ParentLocationDetailViewModel = viewModel(
                                factory = ParentLocationDetailViewModel.Factory(
                                    s.parentId,
                                    eventId,
                                    AppGraph.parentFirebase,
                                ),
                            )
                            ParentLocationDetailScreen(
                                isLoading = vm.isLoading,
                                errorCode = vm.errorCode,
                                event = vm.event,
                                formatTime = vm::formatTime,
                                onBack = { navController.popBackStack() },
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        _intentState.value = intent
    }
}
