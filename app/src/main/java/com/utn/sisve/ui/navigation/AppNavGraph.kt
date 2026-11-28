package com.utn.sisve.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.utn.sisve.domain.model.SessionState
import com.utn.sisve.ui.arrival.PostArrivalScreen
import com.utn.sisve.ui.camera.CameraScreen
import com.utn.sisve.ui.dashboard.DashboardScreen
import com.utn.sisve.ui.dispatch.DispatchScreen
import com.utn.sisve.ui.history.HistoryScreen
import com.utn.sisve.ui.login.LoginScreen
import com.utn.sisve.ui.map.MapScreen
import com.utn.sisve.ui.settings.SettingsScreen
import com.utn.sisve.ui.setup.SetupScreen

@Composable
fun AppNavGraph(
    navController: NavHostController = rememberNavController(),
    startDestination: String = AppRoute.Setup.route,
    initialDispatchId: String? = null,
    viewModel: NavigationViewModel = hiltViewModel()
) {
    val session by viewModel.sessionState.collectAsStateWithLifecycle()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    fun navigateToLogin() {
        navController.navigate(AppRoute.Login.route) {
            popUpTo(navController.graph.id) { inclusive = true }
            launchSingleTop = true
        }
    }

    LaunchedEffect(initialDispatchId, session) {
        if (!initialDispatchId.isNullOrBlank() && session is SessionState.Active) {
            navController.navigate(AppRoute.Dispatch.createRoute(initialDispatchId))
        }
    }

    LaunchedEffect(session) {
        viewModel.incomingDispatchStore.incomingDispatch.collect { callId ->
            if (session is SessionState.Active && viewModel.ambulanceStatusStore.status.value == com.utn.sisve.domain.model.AmbulanceStatus.EN_SERVICIO) {
                navController.navigate(AppRoute.Dispatch.createRoute(callId))
            }
        }
    }

    LaunchedEffect(currentRoute, session) {
        // currentRoute dispara el efecto, pero puede haber cambiado antes de que se ejecute.
        val route = navController.currentDestination?.route
        val requiresAuthentication = route != null && route !in AppRoute.publicRoutes

        if (requiresAuthentication && session !is SessionState.Active) {
            navigateToLogin()
        }
    }

    NavHost(navController = navController, startDestination = startDestination) {

        composable(AppRoute.Setup.route) {
            SetupScreen(
                onSetupComplete = {
                    navController.navigate(AppRoute.Login.route) {
                        popUpTo(AppRoute.Setup.route) { inclusive = true }
                    }
                }
            )
        }

        composable(AppRoute.Login.route) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(AppRoute.Camera.route) {
                        popUpTo(AppRoute.Login.route) { inclusive = true }
                    }
                },
                onReconfigureAmbulance = {
                    navController.navigate(AppRoute.Setup.route) {
                        popUpTo(AppRoute.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(AppRoute.Camera.route) {
            CameraScreen(
                onPhotoCaptured = {
                    navController.navigate(AppRoute.Dashboard.route) {
                        popUpTo(AppRoute.Camera.route) { inclusive = true }
                    }
                }
            )
        }

        composable(AppRoute.Dashboard.route) {
            DashboardScreen(
                onNavigateToSettings = { navController.navigate(AppRoute.Settings.route) },
                onNavigateToHistory = { navController.navigate(AppRoute.History.route) },
                onNavigateToLogin = { navigateToLogin() },
                onDispatchReceived = { callId ->
                    navController.navigate(AppRoute.Dispatch.createRoute(callId))
                },
                onNavigateToMap = {
                    navController.navigate(AppRoute.Map.route)
                }
            )
        }

        composable(AppRoute.Settings.route) {
            SettingsScreen(
                onNavigateBack = { navController.popBackStack() },
                onAmbulanceReset = {
                    navController.navigate(AppRoute.Setup.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = AppRoute.Dispatch.route,
            arguments = listOf(navArgument("callId") { type = NavType.StringType })
        ) { backStackEntry ->
            val callId = backStackEntry.arguments?.getString("callId") ?: ""
            DispatchScreen(
                callId = callId,
                onAccepted = {
                    navController.navigate(AppRoute.Map.route) {
                        popUpTo(AppRoute.Dispatch.route) { inclusive = true }
                    }
                },
                onRejected = {
                    navController.navigate(AppRoute.Dashboard.route) {
                        popUpTo(AppRoute.Dashboard.route) { inclusive = true }
                    }
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(AppRoute.Map.route) {
            MapScreen(
                onNavigateBack = { navController.popBackStack() },
                onArrived = {
                    navController.navigate(AppRoute.PostArrival.route)
                }
            )
        }

        composable(AppRoute.History.route) {
            HistoryScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToDispatch = { callId ->
                    navController.navigate(AppRoute.Dispatch.createRoute(callId))
                },
                onNavigateToMap = {
                    navController.navigate(AppRoute.Map.route)
                }
            )
        }

        composable(AppRoute.PostArrival.route) {
            // El destino de derivacion lo asigna el servidor; recien ahi se vuelve al mapa.
            var transferFailed by remember { mutableStateOf(false) }
            var requestingTransfer by remember { mutableStateOf(false) }

            PostArrivalScreen(
                transferFailed = transferFailed,
                requestingTransfer = requestingTransfer,
                onTransferToHospital = {
                    if (!requestingTransfer) {
                        requestingTransfer = true
                        transferFailed = false
                        viewModel.requestTransportDestination { assigned ->
                            requestingTransfer = false
                            if (assigned) {
                                navController.navigate(AppRoute.Map.route)
                            } else {
                                transferFailed = true
                            }
                        }
                    }
                },
                onFinalizeEmergency = {
                    viewModel.finalizeEmergency()
                    navController.navigate(AppRoute.Dashboard.route) {
                        popUpTo(AppRoute.Dashboard.route) { inclusive = true }
                    }
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}