package com.example.platform

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class PlatformSection(val label: String) {
    MANAGER("Phones"),
    PHONE_VIEW("Phone"),
    TOOLS("Tools"),
    SETTINGS("Settings")
}

data class PlatformUiState(
    val activeSection: PlatformSection = PlatformSection.MANAGER,
    val providerUrl: String = "",
    val isProviderConnected: Boolean = false,
    val ownerUsername: String? = null,
    val capacity: ComputeCapacity? = null,
    val devices: List<VirtualPhoneRecord> = emptyList(),
    val activeDeviceId: String? = null,
    val showCreateScreen: Boolean = false,
    val isBusy: Boolean = false,
    val busyMessage: String? = null,
    val bannerMessage: String? = null,
    val bannerIsError: Boolean = false,
    val lastRootOutput: String? = null,
    val isPhoneFullscreen: Boolean = false
) {
    val activeDevice: VirtualPhoneRecord?
        get() = devices.firstOrNull { it.id == activeDeviceId } ?: devices.firstOrNull()
}

class PlatformViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    private val provider = RemoteCloudProvider()

    private val _uiState = MutableStateFlow(
        PlatformUiState(providerUrl = prefs.getString(KEY_PROVIDER_URL, "").orEmpty())
    )
    val uiState: StateFlow<PlatformUiState> = _uiState.asStateFlow()

    private var pollJob: Job? = null

    init {
        val saved = _uiState.value.providerUrl
        if (saved.isNotBlank()) provider.configure(saved)
    }

    fun selectSection(section: PlatformSection) {
        _uiState.update { it.copy(activeSection = section, showCreateScreen = false, bannerMessage = null) }
    }

    fun updateProviderUrl(url: String) {
        _uiState.update { it.copy(providerUrl = url) }
    }

    fun openCreateScreen(open: Boolean) {
        _uiState.update { it.copy(showCreateScreen = open, bannerMessage = null) }
    }

    fun setPhoneFullscreen(full: Boolean) {
        _uiState.update { it.copy(isPhoneFullscreen = full) }
    }

    fun clearBanner() {
        _uiState.update { it.copy(bannerMessage = null) }
    }

    fun openPhone(deviceId: String) {
        _uiState.update {
            it.copy(
                activeDeviceId = deviceId,
                activeSection = PlatformSection.PHONE_VIEW,
                showCreateScreen = false
            )
        }
    }

    fun connectProvider(url: String, username: String, password: String) {
        val cleaned = url.trim().trimEnd('/')
        if (cleaned.isBlank() || username.isBlank() || password.isBlank()) {
            setBanner("Enter provider HTTPS URL, username, and password.", isError = true)
            return
        }
        provider.configure(cleaned)
        prefs.edit().putString(KEY_PROVIDER_URL, cleaned).apply()

        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, busyMessage = "Connecting to compute provider...", bannerMessage = null) }
            val loginRes = provider.login(username, password)
            if (!loginRes.isSuccess) {
                _uiState.update {
                    it.copy(isBusy = false, busyMessage = null, bannerMessage = loginRes.errorMessage, bannerIsError = true)
                }
                return@launch
            }
            _uiState.update {
                it.copy(
                    isBusy = false,
                    busyMessage = null,
                    isProviderConnected = true,
                    ownerUsername = loginRes.data,
                    bannerMessage = "Connected to remote KVM compute provider.",
                    bannerIsError = false
                )
            }
            refreshDevicesAndCapacity()
            startPolling()
        }
    }

    fun disconnectProvider() {
        pollJob?.cancel()
        viewModelScope.launch {
            provider.logout()
            _uiState.update {
                it.copy(
                    isProviderConnected = false,
                    ownerUsername = null,
                    capacity = null,
                    devices = emptyList(),
                    activeDeviceId = null,
                    bannerMessage = "Disconnected from compute provider.",
                    bannerIsError = false
                )
            }
        }
    }

    fun refreshDevicesAndCapacity() {
        if (!provider.isConnected) return
        viewModelScope.launch {
            val capRes = provider.getCapacity()
            val listRes = provider.listDevices()
            if (listRes.errorCode == "UNAUTHORIZED") {
                handleUnauthorized(listRes.errorMessage)
                return@launch
            }
            _uiState.update { state ->
                val nextDevices = listRes.data ?: state.devices
                state.copy(
                    capacity = capRes.data ?: state.capacity,
                    devices = nextDevices,
                    activeDeviceId = state.activeDeviceId?.takeIf { id -> nextDevices.any { it.id == id } }
                        ?: nextDevices.firstOrNull()?.id
                )
            }
            if (!listRes.isSuccess) {
                setBanner(listRes.errorMessage ?: "Failed to load devices.", isError = true)
            }
        }
    }

    private fun startPolling() {
        pollJob?.cancel()
        pollJob = viewModelScope.launch {
            while (isActive && provider.isConnected) {
                delay(6_000L)
                val listRes = provider.listDevices()
                if (listRes.isSuccess && listRes.data != null) {
                    _uiState.update { it.copy(devices = listRes.data) }
                } else if (listRes.errorCode == "UNAUTHORIZED") {
                    handleUnauthorized(listRes.errorMessage)
                }
            }
        }
    }

    fun createDevice(spec: CreatePhoneSpec) {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, busyMessage = "Provisioning ${spec.name}...") }
            val res = provider.createDevice(spec)
            _uiState.update { it.copy(isBusy = false, busyMessage = null) }
            if (res.isSuccess && res.data != null) {
                _uiState.update {
                    it.copy(
                        showCreateScreen = false,
                        activeDeviceId = res.data.id,
                        bannerMessage = "Created ${res.data.name}.",
                        bannerIsError = false
                    )
                }
                refreshDevicesAndCapacity()
            } else {
                setBanner(res.errorMessage ?: "Device creation failed.", isError = true)
            }
        }
    }

    fun startDevice(id: String) = deviceAction("Starting virtual Android phone...") { provider.startDevice(id) }
    fun stopDevice(id: String) = deviceAction("Stopping virtual Android phone...") { provider.stopDevice(id) }
    fun restartDevice(id: String) = deviceAction("Restarting virtual Android phone...") { provider.restartDevice(id) }
    fun deleteDevice(id: String) = deviceAction("Deleting virtual Android phone...") { provider.deleteDevice(id) }
    fun renameDevice(id: String, name: String) = deviceAction("Renaming device...") { provider.renameDevice(id, name) }

    fun cloneDevice(id: String, newName: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, busyMessage = "Cloning device image...") }
            val res = provider.cloneDevice(id, newName)
            _uiState.update { it.copy(isBusy = false, busyMessage = null) }
            if (res.isSuccess) {
                setBanner("Cloned as ${res.data?.name ?: newName}.", isError = false)
                refreshDevicesAndCapacity()
            } else {
                setBanner(res.errorMessage ?: "Clone failed.", isError = true)
            }
        }
    }

    fun verifyRoot(id: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, busyMessage = "Verifying uid=0 root on device...") }
            val res = provider.verifyRoot(id)
            _uiState.update { it.copy(isBusy = false, busyMessage = null) }
            if (res.isSuccess && res.data != null) {
                val (verified, output) = res.data
                _uiState.update {
                    it.copy(
                        lastRootOutput = output,
                        bannerMessage = if (verified) "Root ACTIVE: $output" else "Root INACTIVE: $output",
                        bannerIsError = !verified
                    )
                }
                refreshDevicesAndCapacity()
            } else {
                setBanner(res.errorMessage ?: "Root verification failed.", isError = true)
            }
        }
    }

    fun sendRemoteInput(
        deviceId: String,
        action: String,
        x: Int? = null,
        y: Int? = null,
        x2: Int? = null,
        y2: Int? = null,
        text: String? = null,
        keyCode: String? = null
    ) {
        viewModelScope.launch {
            val res = provider.sendInput(deviceId, action, x, y, x2, y2, text, keyCode)
            if (!res.isSuccess) {
                setBanner(res.errorMessage ?: "Remote input rejected.", isError = true)
            }
        }
    }

    private fun deviceAction(label: String, block: suspend () -> ProviderResult<String>) {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, busyMessage = label) }
            val res = block()
            _uiState.update { it.copy(isBusy = false, busyMessage = null) }
            if (res.isSuccess) {
                setBanner(res.data ?: "Done.", isError = false)
                refreshDevicesAndCapacity()
            } else if (res.errorCode == "UNAUTHORIZED") {
                handleUnauthorized(res.errorMessage)
            } else {
                setBanner(res.errorMessage ?: "Operation failed.", isError = true)
            }
        }
    }

    private fun handleUnauthorized(msg: String?) {
        pollJob?.cancel()
        provider.clearSession()
        _uiState.update {
            it.copy(
                isProviderConnected = false,
                ownerUsername = null,
                bannerMessage = msg ?: "Session expired. Sign in again.",
                bannerIsError = true
            )
        }
    }

    private fun setBanner(msg: String, isError: Boolean) {
        _uiState.update { it.copy(bannerMessage = msg, bannerIsError = isError) }
    }

    companion object {
        private const val PREFS = "sn_platform_provider_prefs"
        private const val KEY_PROVIDER_URL = "provider_url"
    }
}
