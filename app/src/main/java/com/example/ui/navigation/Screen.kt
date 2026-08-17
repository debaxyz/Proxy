package com.example.ui.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Activation : Screen("activation")
    object Dashboard : Screen("dashboard")
    object Servers : Screen("servers")
    object ServerEditor : Screen("server_editor/{serverId}") {
        fun createRoute(serverId: Long = 0L) = "server_editor/$serverId"
    }
    object Subscriptions : Screen("subscriptions")
    object Routing : Screen("routing")
    object Dns : Screen("dns")
    object PerAppProxy : Screen("per_app_proxy")
    object Stats : Screen("stats")
    object Settings : Screen("settings")
    object AdvancedSettings : Screen("advanced_settings")
    object QrScanner : Screen("qr_scanner")
    object About : Screen("about")
}
