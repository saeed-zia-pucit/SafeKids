package com.safekids.watch

import android.Manifest
import android.app.Application
import android.os.Build
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import kotlinx.coroutines.launch
import com.safekids.watch.data.model.CallSessionFields
import com.safekids.watch.ui.call.ChildActiveCallRoute
import com.safekids.watch.ui.home.ChildPredefinedMessagesScreen
import com.safekids.watch.ui.home.HomeScreen
import com.safekids.watch.ui.home.HomeViewModel
import com.safekids.watch.ui.navigation.Routes
import com.safekids.watch.ui.pairing.PairingScreen
import com.safekids.watch.ui.pairing.PairingViewModel
import com.safekids.watch.ui.theme.SafeKidsTheme

class MainActivity : ComponentActivity() {
    /** Runs after the system location permission dialog finishes (allow or deny). */
    private var afterLocationPermission: (() -> Unit)? = null

    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) {
        afterLocationPermission?.invoke()
        afterLocationPermission = null
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SafeKidsTheme {
                val navController = rememberNavController()
                val scope = rememberCoroutineScope()

                val childSession by AppGraph.sessionStore.session.collectAsStateWithLifecycle(
                    initialValue = null,
                )

                LaunchedEffect(childSession?.childId) {
                    if (childSession != null) {
                        navController.navigate(Routes.ChildHome) {
                            launchSingleTop = true
                            popUpTo(0) { inclusive = true }
                        }
                    } else {
                        navController.navigate(Routes.Pairing) {
                            launchSingleTop = true
                            popUpTo(0) { inclusive = true }
                        }
                    }
                }
                Surface(modifier = Modifier.fillMaxSize()) {
                    NavHost(
                        navController = navController,
                        startDestination = Routes.Pairing,
                    ) {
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
                                    navController.navigate(Routes.Pairing) {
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
                                    AppGraph.callSignaling,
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
                                outboundCallBanner = vm.outboundCallBanner,
                                onNotifyParentAudioCall = { vm.requestParentCall(audioOnly = true) },
                                onNotifyParentVideoCall = { vm.requestParentCall(audioOnly = false) },
                                incomingCallInvite = vm.incomingCallInvite,
                                onAcceptIncomingCall = { invite ->
                                    val video = invite.type == CallSessionFields.TYPE_VIDEO
                                    navController.navigate(
                                        "child_active_call/" +
                                            "${Uri.encode(invite.parentId)}/" +
                                            "${Uri.encode(invite.callId)}/" +
                                            if (video) 1 else 0,
                                    )
                                    vm.clearIncomingCallInvite()
                                },
                                onDeclineIncomingCall = vm::declineIncomingCall,
                            )
                        }

                        composable(
                            route = Routes.ChildActiveCall,
                            arguments = listOf(
                                navArgument("parentId") { type = NavType.StringType },
                                navArgument("callId") { type = NavType.StringType },
                                navArgument("videoFlag") {
                                    type = NavType.IntType
                                    defaultValue = 0
                                },
                            ),
                        ) { entry ->
                            val s = childSession
                            if (s == null) {
                                LaunchedEffect(Unit) {
                                    navController.navigate(Routes.Pairing) {
                                        popUpTo(0) { inclusive = true }
                                    }
                                }
                                return@composable
                            }
                            val parentId = entry.arguments?.getString("parentId").orEmpty()
                            val callId = entry.arguments?.getString("callId").orEmpty()
                            val isVideo =
                                (entry.arguments?.getInt("videoFlag") ?: 0) != 0
                            if (parentId.isBlank() || callId.isBlank()) {
                                LaunchedEffect(Unit) { navController.popBackStack() }
                                return@composable
                            }
                            ChildActiveCallRoute(
                                session = s,
                                parentId = parentId,
                                callId = callId,
                                isVideoCall = isVideo,
                                signaling = AppGraph.callSignaling,
                                onFinished = { navController.popBackStack() },
                            )
                        }

                        composable(Routes.ChildPredefinedMessages) {
                            val s = childSession
                            if (s == null) {
                                LaunchedEffect(Unit) {
                                    navController.navigate(Routes.Pairing) {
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
                                    AppGraph.callSignaling,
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
                    }
                }
            }
        }
    }
}
