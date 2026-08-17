package com.example.ui.viewmodel

import android.app.Application
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.NexusApplication
import com.example.data.model.RoutingRuleEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class InstalledAppItem(
    val packageName: String,
    val appName: String,
    val icon: Drawable?,
    val isSelected: Boolean
)

data class SettingsUiState(
    val themeMode: String = "dark", // dark, light, system
    val startOnBoot: Boolean = false,
    val autoReconnect: Boolean = true,
    val dnsProvider: String = "Cloudflare",
    val dnsServers: String = "1.1.1.1, 1.0.0.1",
    val dohUrl: String = "https://cloudflare-dns.com/dns-query",
    val fakeDns: Boolean = true,
    val ipv6Enabled: Boolean = true,
    val routingMode: String = "Rule Based", // Global Proxy, Rule Based, Direct, Proxy
    val perAppMode: String = "ALL", // ALL, ALLOW_SELECTED, EXCLUDE_SELECTED
    val selectedApps: Set<String> = emptySet(),
    val mtu: String = "1500",
    val sniffing: Boolean = true,
    val muxEnabled: Boolean = false,
    val logLevel: String = "warning",
    val routingRules: List<RoutingRuleEntity> = emptyList(),
    val isAppListLoading: Boolean = false
)

class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as NexusApplication
    private val settingsRepo = app.settingsRepository
    private val routingRepo = app.routingRepository

    private val _installedApps = MutableStateFlow<List<InstalledAppItem>>(emptyList())
    val installedApps: StateFlow<List<InstalledAppItem>> = _installedApps.asStateFlow()

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = combine(
        _uiState,
        routingRepo.allRules
    ) { state, rules ->
        state.copy(routingRules = rules)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SettingsUiState()
    )

    init {
        loadSettings()
        loadInstalledApps()
    }

    private fun loadSettings() {
        viewModelScope.launch {
            val theme = settingsRepo.getSettingDirect("theme_mode", "dark")
            val boot = settingsRepo.getBoolean("start_on_boot", false)
            val autoRec = settingsRepo.getBoolean("auto_reconnect", true)
            val dnsProv = settingsRepo.getSettingDirect("dns_provider", "Cloudflare")
            val dnsSrv = settingsRepo.getSettingDirect("dns_servers", "1.1.1.1, 1.0.0.1")
            val doh = settingsRepo.getSettingDirect("dns_doh_url", "https://cloudflare-dns.com/dns-query")
            val fake = settingsRepo.getBoolean("fake_dns", true)
            val ipv6 = settingsRepo.getBoolean("ipv6_enabled", true)
            val rMode = settingsRepo.getSettingDirect("routing_mode", "Rule Based")
            val pMode = settingsRepo.getSettingDirect("per_app_mode", "ALL")
            val pPackagesStr = settingsRepo.getSettingDirect("per_app_packages", "")
            val pSet = if (pPackagesStr.isBlank()) emptySet() else pPackagesStr.split(",").map { it.trim() }.toSet()
            val mtuVal = settingsRepo.getSettingDirect("mtu", "1500")
            val sniff = settingsRepo.getBoolean("sniffing", true)
            val mux = settingsRepo.getBoolean("mux_enabled", false)
            val log = settingsRepo.getSettingDirect("log_level", "warning")

            _uiState.value = _uiState.value.copy(
                themeMode = theme,
                startOnBoot = boot,
                autoReconnect = autoRec,
                dnsProvider = dnsProv,
                dnsServers = dnsSrv,
                dohUrl = doh,
                fakeDns = fake,
                ipv6Enabled = ipv6,
                routingMode = rMode,
                perAppMode = pMode,
                selectedApps = pSet,
                mtu = mtuVal,
                sniffing = sniff,
                muxEnabled = mux,
                logLevel = log
            )
        }
    }

    fun setThemeMode(mode: String) {
        viewModelScope.launch {
            settingsRepo.setSetting("theme_mode", mode)
            _uiState.value = _uiState.value.copy(themeMode = mode)
        }
    }

    fun setStartOnBoot(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepo.setBoolean("start_on_boot", enabled)
            _uiState.value = _uiState.value.copy(startOnBoot = enabled)
        }
    }

    fun setAutoReconnect(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepo.setBoolean("auto_reconnect", enabled)
            _uiState.value = _uiState.value.copy(autoReconnect = enabled)
        }
    }

    fun setDnsPreset(provider: String) {
        val (servers, doh) = when (provider) {
            "Cloudflare" -> "1.1.1.1, 1.0.0.1, 2606:4700:4700::1111" to "https://cloudflare-dns.com/dns-query"
            "Google" -> "8.8.8.8, 8.8.4.4, 2001:4860:4860::8888" to "https://dns.google/dns-query"
            "Quad9" -> "9.9.9.9, 149.112.112.112" to "https://dns.quad9.net/dns-query"
            "AdGuard" -> "94.140.14.14, 94.140.15.15" to "https://dns.adguard.com/dns-query"
            "System" -> "System Default" to ""
            else -> _uiState.value.dnsServers to _uiState.value.dohUrl
        }

        viewModelScope.launch {
            settingsRepo.setSetting("dns_provider", provider)
            settingsRepo.setSetting("dns_servers", servers)
            settingsRepo.setSetting("dns_doh_url", doh)
            _uiState.value = _uiState.value.copy(
                dnsProvider = provider,
                dnsServers = servers,
                dohUrl = doh
            )
        }
    }

    fun setCustomDns(servers: String, dohUrl: String) {
        viewModelScope.launch {
            settingsRepo.setSetting("dns_provider", "Custom")
            settingsRepo.setSetting("dns_servers", servers)
            settingsRepo.setSetting("dns_doh_url", dohUrl)
            _uiState.value = _uiState.value.copy(
                dnsProvider = "Custom",
                dnsServers = servers,
                dohUrl = dohUrl
            )
        }
    }

    fun setFakeDns(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepo.setBoolean("fake_dns", enabled)
            _uiState.value = _uiState.value.copy(fakeDns = enabled)
        }
    }

    fun setIpv6(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepo.setBoolean("ipv6_enabled", enabled)
            _uiState.value = _uiState.value.copy(ipv6Enabled = enabled)
        }
    }

    fun setRoutingMode(mode: String) {
        viewModelScope.launch {
            settingsRepo.setSetting("routing_mode", mode)
            _uiState.value = _uiState.value.copy(routingMode = mode)
        }
    }

    fun setPerAppMode(mode: String) {
        viewModelScope.launch {
            settingsRepo.setSetting("per_app_mode", mode)
            _uiState.value = _uiState.value.copy(perAppMode = mode)
        }
    }

    fun toggleAppSelection(packageName: String) {
        val current = _uiState.value.selectedApps.toMutableSet()
        if (current.contains(packageName)) {
            current.remove(packageName)
        } else {
            current.add(packageName)
        }
        val serialized = current.joinToString(",")

        viewModelScope.launch {
            settingsRepo.setSetting("per_app_packages", serialized)
            _uiState.value = _uiState.value.copy(selectedApps = current)
            updateInstalledAppsSelection(current)
        }
    }

    fun selectAllApps() {
        val allPkgs = _installedApps.value.map { it.packageName }.toSet()
        viewModelScope.launch {
            settingsRepo.setSetting("per_app_packages", allPkgs.joinToString(","))
            _uiState.value = _uiState.value.copy(selectedApps = allPkgs)
            updateInstalledAppsSelection(allPkgs)
        }
    }

    fun clearAllApps() {
        viewModelScope.launch {
            settingsRepo.setSetting("per_app_packages", "")
            _uiState.value = _uiState.value.copy(selectedApps = emptySet())
            updateInstalledAppsSelection(emptySet())
        }
    }

    private fun updateInstalledAppsSelection(selected: Set<String>) {
        _installedApps.value = _installedApps.value.map { app ->
            app.copy(isSelected = selected.contains(app.packageName))
        }
    }

    fun loadInstalledApps() {
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.value = _uiState.value.copy(isAppListLoading = true)
            val pm = getApplication<Application>().packageManager
            val packages = pm.getInstalledApplications(PackageManager.GET_META_DATA)
            val list = mutableListOf<InstalledAppItem>()
            val selected = _uiState.value.selectedApps

            for (appInfo in packages) {
                // Exclude system framework if desired or show user-installed first
                val isSystemApp = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                val appName = pm.getApplicationLabel(appInfo).toString()
                val icon = try {
                    pm.getApplicationIcon(appInfo)
                } catch (e: Exception) {
                    null
                }
                list.add(
                    InstalledAppItem(
                        packageName = appInfo.packageName,
                        appName = appName,
                        icon = icon,
                        isSelected = selected.contains(appInfo.packageName)
                    )
                )
            }

            // Sort: Selected first, then user apps, then alphabetical
            val sorted = list.sortedWith(
                compareByDescending<InstalledAppItem> { it.isSelected }
                    .thenBy { it.appName.lowercase() }
            )

            withContext(Dispatchers.Main) {
                _installedApps.value = sorted
                _uiState.value = _uiState.value.copy(isAppListLoading = false)
            }
        }
    }

    fun setAdvancedOptions(mtu: String, sniffing: Boolean, mux: Boolean, logLevel: String) {
        viewModelScope.launch {
            settingsRepo.setSetting("mtu", mtu)
            settingsRepo.setBoolean("sniffing", sniffing)
            settingsRepo.setBoolean("mux_enabled", mux)
            settingsRepo.setSetting("log_level", logLevel)
            _uiState.value = _uiState.value.copy(
                mtu = mtu,
                sniffing = sniffing,
                muxEnabled = mux,
                logLevel = logLevel
            )
        }
    }

    fun addRoutingRule(rule: RoutingRuleEntity) {
        viewModelScope.launch {
            routingRepo.insertRule(rule)
        }
    }

    fun deleteRoutingRule(rule: RoutingRuleEntity) {
        viewModelScope.launch {
            routingRepo.deleteRule(rule)
        }
    }

    fun toggleRoutingRule(rule: RoutingRuleEntity) {
        viewModelScope.launch {
            routingRepo.updateRule(rule.copy(enabled = !rule.enabled))
        }
    }
}
