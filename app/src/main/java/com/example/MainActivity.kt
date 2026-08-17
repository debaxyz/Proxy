package com.example

import android.app.Activity
import android.content.Intent
import android.net.VpnService
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.navigation.Screen
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.ActivationScreen
import com.example.ui.screens.AdvancedSettingsScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DnsScreen
import com.example.ui.screens.PerAppProxyScreen
import com.example.ui.screens.QrScannerScreen
import com.example.ui.screens.RoutingScreen
import com.example.ui.screens.ServerEditorScreen
import com.example.ui.screens.ServersScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.StatsScreen
import com.example.ui.screens.SubscriptionsScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.Navy900
import com.example.ui.viewmodel.AuthViewModel
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.ServerViewModel
import com.example.ui.viewmodel.SettingsViewModel
import com.example.ui.viewmodel.SubscriptionViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Navy900
                ) {
                    NexusApp(
                        activity = this,
                        intent = intent
                    )
                }
            }
        }
    }
}

@Composable
fun NexusApp(
    activity: Activity,
    intent: Intent?
) {
    val navController = rememberNavController()

    val mainViewModel: MainViewModel = viewModel()
    val authViewModel: AuthViewModel = viewModel()
    val serverViewModel: ServerViewModel = viewModel()
    val settingsViewModel: SettingsViewModel = viewModel()
    val subscriptionViewModel: SubscriptionViewModel = viewModel()

    val appState by mainViewModel.appState.collectAsStateWithLifecycle()
    val authState by authViewModel.uiState.collectAsStateWithLifecycle()

    // Handle VPN Permission request from system
    val vpnPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            mainViewModel.startVpnWithSelectedServer()
        } else {
            Toast.makeText(activity, "VPN permission is required to start proxy tunnel", Toast.LENGTH_SHORT).show()
        }
    }

    fun requestVpnPermission() {
        val vpnIntent = VpnService.prepare(activity)
        if (vpnIntent != null) {
            vpnPermissionLauncher.launch(vpnIntent)
        } else {
            mainViewModel.startVpnWithSelectedServer()
        }
    }

    // Handle deep link / imported scheme
    LaunchedEffect(intent) {
        val uri = intent?.data
        if (uri != null) {
            val scheme = uri.scheme?.lowercase()
            if (scheme in listOf("vless", "vmess", "trojan", "ss", "wireguard")) {
                serverViewModel.importFromUri(uri.toString())
                Toast.makeText(activity, "Imported configuration node", Toast.LENGTH_SHORT).show()
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(
                isAuthenticated = authState.isAuthenticated,
                onNavigateToDashboard = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                },
                onNavigateToActivation = {
                    navController.navigate(Screen.Activation.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Activation.route) {
            ActivationScreen(
                authViewModel = authViewModel,
                onActivationSuccess = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Activation.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Dashboard.route) {
            DashboardScreen(
                mainViewModel = mainViewModel,
                onNavigateToServers = { navController.navigate(Screen.Servers.route) },
                onNavigateToSubscriptions = { navController.navigate(Screen.Subscriptions.route) },
                onNavigateToRouting = { navController.navigate(Screen.Routing.route) },
                onNavigateToDns = { navController.navigate(Screen.Dns.route) },
                onNavigateToPerApp = { navController.navigate(Screen.PerAppProxy.route) },
                onNavigateToStats = { navController.navigate(Screen.Stats.route) },
                onNavigateToSettings = { navController.navigate(Screen.Settings.route) },
                onNavigateToQr = { navController.navigate(Screen.QrScanner.route) },
                onNavigateToActivation = { navController.navigate(Screen.Activation.route) },
                onRequestVpnPermission = { requestVpnPermission() }
            )
        }

        composable(Screen.Servers.route) {
            ServersScreen(
                serverViewModel = serverViewModel,
                selectedServerId = appState.selectedServer?.id ?: 0L,
                onSelectServer = { server ->
                    mainViewModel.selectServer(server)
                    navController.popBackStack()
                },
                onNavigateBack = { navController.popBackStack() },
                onNavigateToEditor = { serverId ->
                    navController.navigate(Screen.ServerEditor.createRoute(serverId))
                },
                onNavigateToQr = { navController.navigate(Screen.QrScanner.route) }
            )
        }

        composable(
            route = Screen.ServerEditor.route,
            arguments = listOf(navArgument("serverId") { type = NavType.LongType; defaultValue = 0L })
        ) { backStackEntry ->
            val serverId = backStackEntry.arguments?.getLong("serverId") ?: 0L
            ServerEditorScreen(
                serverId = serverId,
                serverViewModel = serverViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Subscriptions.route) {
            SubscriptionsScreen(
                subscriptionViewModel = subscriptionViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Routing.route) {
            RoutingScreen(
                settingsViewModel = settingsViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Dns.route) {
            DnsScreen(
                settingsViewModel = settingsViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.PerAppProxy.route) {
            PerAppProxyScreen(
                settingsViewModel = settingsViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Stats.route) {
            StatsScreen(
                mainViewModel = mainViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Settings.route) {
            SettingsScreen(
                settingsViewModel = settingsViewModel,
                onNavigateToAdvanced = { navController.navigate(Screen.AdvancedSettings.route) },
                onNavigateToAbout = { navController.navigate(Screen.About.route) },
                onNavigateToActivation = { navController.navigate(Screen.Activation.route) },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.AdvancedSettings.route) {
            AdvancedSettingsScreen(
                settingsViewModel = settingsViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.QrScanner.route) {
            QrScannerScreen(
                serverViewModel = serverViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.About.route) {
            AboutScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
