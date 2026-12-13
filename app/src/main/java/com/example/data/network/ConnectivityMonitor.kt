package com.example.data.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.Build
import com.example.data.preferences.LowDataSetting
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine

enum class NetworkMode {
    ONLINE,
    LOW_DATA,
    OFFLINE,
    SYNCING
}

data class ConnectivitySnapshot(
    val mode: NetworkMode = NetworkMode.ONLINE,
    val hasInternet: Boolean = true,
    val isWifi: Boolean = false,
    val isCellular: Boolean = false,
    val isMetered: Boolean = false,
    val isSlowConnection: Boolean = false,
    val downstreamKbps: Int = 0,
    val transportLabel: String = "Checking connection...",
    val statusHeadline: String = "Connected to the internet.",
    val isSyncing: Boolean = false,
    val lowDataSetting: LowDataSetting = LowDataSetting.AUTO
) {
    val canUseCloudAi: Boolean
        get() = hasInternet && mode != NetworkMode.OFFLINE

    val shouldMinimizeData: Boolean
        get() = mode == NetworkMode.LOW_DATA || lowDataSetting == LowDataSetting.ALWAYS_ON
}

class ConnectivityMonitor(context: Context) {

    private val connectivityManager =
        context.applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    private data class RawNetworkState(
        val hasInternet: Boolean = false,
        val isWifi: Boolean = false,
        val isCellular: Boolean = false,
        val isMetered: Boolean = false,
        val isSlow: Boolean = false,
        val downstreamKbps: Int = 0
    )

    private val rawState = MutableStateFlow(readCurrentNetworkState())
    private val lowDataSettingFlow = MutableStateFlow(LowDataSetting.AUTO)
    private val syncingFlow = MutableStateFlow(false)

    private val _snapshot = MutableStateFlow(
        computeSnapshot(rawState.value, lowDataSettingFlow.value, syncingFlow.value)
    )
    val snapshot: StateFlow<ConnectivitySnapshot> = _snapshot.asStateFlow()

    private val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            refreshNetworkState()
        }

        override fun onLost(network: Network) {
            refreshNetworkState()
        }

        override fun onCapabilitiesChanged(
            network: Network,
            networkCapabilities: NetworkCapabilities
        ) {
            refreshNetworkState()
        }
    }

    init {
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                connectivityManager.registerDefaultNetworkCallback(networkCallback)
            } else {
                val request = NetworkRequest.Builder()
                    .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                    .build()
                connectivityManager.registerNetworkCallback(request, networkCallback)
            }
        }
    }

    suspend fun observeCombinedUpdates() {
        combine(rawState, lowDataSettingFlow, syncingFlow) { raw, lowData, syncing ->
            computeSnapshot(raw, lowData, syncing)
        }.collect { combined ->
            _snapshot.value = combined
        }
    }

    fun setLowDataSetting(setting: LowDataSetting) {
        lowDataSettingFlow.value = setting
        _snapshot.value = computeSnapshot(rawState.value, setting, syncingFlow.value)
    }

    fun setSyncing(syncing: Boolean) {
        syncingFlow.value = syncing
        _snapshot.value = computeSnapshot(rawState.value, lowDataSettingFlow.value, syncing)
    }

    fun refreshNetworkState() {
        val raw = readCurrentNetworkState()
        rawState.value = raw
        _snapshot.value = computeSnapshot(raw, lowDataSettingFlow.value, syncingFlow.value)
    }

    private fun readCurrentNetworkState(): RawNetworkState {
        return runCatching {
            val activeNetwork = connectivityManager.activeNetwork ?: return RawNetworkState()
            val caps = connectivityManager.getNetworkCapabilities(activeNetwork)
                ?: return RawNetworkState()

            val hasInternet = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                (Build.VERSION.SDK_INT < Build.VERSION_CODES.M ||
                    caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED))

            val isWifi = caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
            val isCellular = caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
            val isNotMetered = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED)
            val isMetered = !isNotMetered || connectivityManager.isActiveNetworkMetered
            val downstream = caps.linkDownstreamBandwidthKbps
            // Consider < 1.5 Mbps (1500 Kbps) slow when reported (>0)
            val isSlow = downstream in 1..1500

            RawNetworkState(
                hasInternet = hasInternet,
                isWifi = isWifi,
                isCellular = isCellular,
                isMetered = isMetered,
                isSlow = isSlow,
                downstreamKbps = downstream
            )
        }.getOrDefault(RawNetworkState())
    }

    private fun computeSnapshot(
        raw: RawNetworkState,
        setting: LowDataSetting,
        isSyncing: Boolean
    ): ConnectivitySnapshot {
        val mode = when {
            !raw.hasInternet -> NetworkMode.OFFLINE
            isSyncing -> NetworkMode.SYNCING
            setting == LowDataSetting.ALWAYS_ON -> NetworkMode.LOW_DATA
            setting == LowDataSetting.AUTO && (raw.isSlow || (raw.isCellular && raw.isMetered)) -> NetworkMode.LOW_DATA
            else -> NetworkMode.ONLINE
        }

        val transportLabel = when {
            !raw.hasInternet -> "No Internet Connection"
            raw.isWifi && !raw.isMetered -> "Wi-Fi (Unmetered)"
            raw.isWifi -> "Wi-Fi (Metered)"
            raw.isCellular && raw.isSlow -> "Mobile Data (Slow)"
            raw.isCellular -> "Mobile Data (Metered)"
            else -> "Connected Network"
        }

        val headline = when (mode) {
            NetworkMode.ONLINE -> "Connected to the internet."
            NetworkMode.OFFLINE -> "No internet connection. Offline Bible mode is active."
            NetworkMode.LOW_DATA -> "Limited connectivity mode is active."
            NetworkMode.SYNCING -> "Local data is synchronizing."
        }

        return ConnectivitySnapshot(
            mode = mode,
            hasInternet = raw.hasInternet,
            isWifi = raw.isWifi,
            isCellular = raw.isCellular,
            isMetered = raw.isMetered,
            isSlowConnection = raw.isSlow,
            downstreamKbps = raw.downstreamKbps,
            transportLabel = transportLabel,
            statusHeadline = headline,
            isSyncing = isSyncing,
            lowDataSetting = setting
        )
    }
}
