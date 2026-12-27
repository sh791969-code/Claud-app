package com.example.sncloud

import android.app.Application
import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class SnUiState(
    val serverUrl: String = "",
    val isAuthenticated: Boolean = false,
    val session: AuthSession? = null,
    val activeTab: SnNavTab = SnNavTab.DASHBOARD,
    val isLoading: Boolean = false,
    val actionInProgress: String? = null,
    val bannerMessage: String? = null,
    val bannerIsError: Boolean = false,
    val lastErrorCode: String? = null,
    val deviceStatus: DeviceStatus? = null,
    val deviceInfo: DeviceInfo? = null,
    val metrics: DeviceMetrics? = null,
    val rootStatus: RootStatus? = null,
    val lastRootVerify: RootVerifyResult? = null,
    val rootPermissions: List<RootPermissionEntry> = emptyList(),
    val rootLogs: List<RootLogEntry> = emptyList(),
    val streamSession: StreamSession? = null,
    val currentFileDir: String = "/sdcard",
    val files: List<RemoteFileEntry> = emptyList(),
    val installedApps: List<InstalledAppEntry> = emptyList(),
    val includeSystemApps: Boolean = false,
    val autoRefreshMetrics: Boolean = true,
    val isRemoteFullscreen: Boolean = false
)

class SnCloudViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val api = SnApiClient()

    private val _uiState = MutableStateFlow(
        SnUiState(
            serverUrl = prefs.getString(KEY_SERVER_URL, "").orEmpty()
        )
    )
    val uiState: StateFlow<SnUiState> = _uiState.asStateFlow()

    private var pollingJob: Job? = null

    init {
        val savedUrl = _uiState.value.serverUrl
        if (savedUrl.isNotBlank()) {
            api.configure(savedUrl)
        }
    }

    fun updateServerUrl(url: String) {
        _uiState.update { it.copy(serverUrl = url, bannerMessage = null) }
    }

    fun setTab(tab: SnNavTab) {
        _uiState.update { it.copy(activeTab = tab, bannerMessage = null) }
        if (!_uiState.value.isAuthenticated) return
        when (tab) {
            SnNavTab.DASHBOARD -> refreshDashboard()
            SnNavTab.PHONE -> refreshStreamStatus()
            SnNavTab.ROOT -> refreshRoot()
            SnNavTab.FILES -> listFiles(_uiState.value.currentFileDir)
            SnNavTab.APPS -> refreshApps(_uiState.value.includeSystemApps)
            SnNavTab.MONITOR -> refreshMetrics()
            SnNavTab.SETTINGS -> refreshDeviceInfo()
        }
    }

    fun clearBanner() {
        _uiState.update { it.copy(bannerMessage = null, lastErrorCode = null) }
    }

    fun setRemoteFullscreen(fullscreen: Boolean) {
        _uiState.update { it.copy(isRemoteFullscreen = fullscreen) }
    }

    fun toggleAutoRefreshMetrics(enabled: Boolean) {
        _uiState.update { it.copy(autoRefreshMetrics = enabled) }
        if (enabled && _uiState.value.isAuthenticated) {
            startPolling()
        } else {
            pollingJob?.cancel()
        }
    }

    fun login(serverUrl: String, username: String, password: String) {
        val cleanedUrl = api.normalizeBaseUrl(serverUrl)
        if (!api.isValidServerUrl(cleanedUrl)) {
            setError("INVALID_URL", "Enter a valid HTTPS server URL (e.g., https://cloud.example.com).")
            return
        }
        if (username.isBlank() || password.isBlank()) {
            setError("VALIDATION", "Username and password are required.")
            return
        }
        api.configure(cleanedUrl)
        prefs.edit().putString(KEY_SERVER_URL, cleanedUrl).apply()

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, serverUrl = cleanedUrl, bannerMessage = null) }
            when (val res = api.login(username, password)) {
                is SnApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isAuthenticated = true,
                            session = res.data,
                            bannerMessage = "Connected to SN Cloud Phone server.",
                            bannerIsError = false,
                            lastErrorCode = null
                        )
                    }
                    refreshDashboard()
                    startPolling()
                }
                is SnApiResult.Error -> {
                    _uiState.update { it.copy(isLoading = false) }
                    setError(res.code, res.message)
                }
            }
        }
    }

    fun logout() {
        pollingJob?.cancel()
        viewModelScope.launch {
            api.logout()
            _uiState.update {
                SnUiState(
                    serverUrl = it.serverUrl,
                    bannerMessage = "Signed out.",
                    bannerIsError = false
                )
            }
        }
    }

    private fun startPolling() {
        pollingJob?.cancel()
        pollingJob = viewModelScope.launch {
            while (isActive && _uiState.value.isAuthenticated && _uiState.value.autoRefreshMetrics) {
                delay(5_000L)
                if (_uiState.value.activeTab == SnNavTab.DASHBOARD || _uiState.value.activeTab == SnNavTab.MONITOR) {
                    refreshStatusQuietly()
                    refreshMetricsQuietly()
                }
            }
        }
    }

    fun refreshDashboard() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val statusRes = api.getDeviceStatus()
            val metricsRes = api.getMetrics()
            val infoRes = api.getDeviceInfo()
            _uiState.update { state ->
                state.copy(
                    isLoading = false,
                    deviceStatus = (statusRes as? SnApiResult.Success)?.data ?: state.deviceStatus,
                    metrics = (metricsRes as? SnApiResult.Success)?.data ?: state.metrics,
                    deviceInfo = (infoRes as? SnApiResult.Success)?.data ?: state.deviceInfo
                )
            }
            if (statusRes is SnApiResult.Error) {
                handleAuthOrError(statusRes)
            }
        }
    }

    private suspend fun refreshStatusQuietly() {
        when (val res = api.getDeviceStatus()) {
            is SnApiResult.Success -> _uiState.update { it.copy(deviceStatus = res.data) }
            is SnApiResult.Error -> if (res.code == "UNAUTHORIZED") handleAuthOrError(res)
        }
    }

    private suspend fun refreshMetricsQuietly() {
        when (val res = api.getMetrics()) {
            is SnApiResult.Success -> _uiState.update { it.copy(metrics = res.data) }
            is SnApiResult.Error -> if (res.code == "UNAUTHORIZED") handleAuthOrError(res)
        }
    }

    fun refreshMetrics() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            when (val res = api.getMetrics()) {
                is SnApiResult.Success -> _uiState.update { it.copy(isLoading = false, metrics = res.data) }
                is SnApiResult.Error -> {
                    _uiState.update { it.copy(isLoading = false) }
                    handleAuthOrError(res)
                }
            }
        }
    }

    fun refreshDeviceInfo() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            when (val res = api.getDeviceInfo()) {
                is SnApiResult.Success -> _uiState.update { it.copy(isLoading = false, deviceInfo = res.data) }
                is SnApiResult.Error -> {
                    _uiState.update { it.copy(isLoading = false) }
                    handleAuthOrError(res)
                }
            }
        }
    }

    // ---- Device lifecycle ----

    fun startPhone() = runAction("Starting Android 14 emulator...") {
        api.startDevice()
    }

    fun stopPhone() = runAction("Stopping cloud phone...") {
        api.stopDevice()
    }

    fun restartPhone() = runAction("Restarting cloud phone...") {
        api.restartDevice()
    }

    fun saveDeviceSettings(update: DeviceSettingsUpdate) {
        viewModelScope.launch {
            _uiState.update { it.copy(actionInProgress = "Saving device settings...") }
            when (val res = api.updateDeviceSettings(update)) {
                is SnApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            actionInProgress = null,
                            bannerMessage = res.data.message,
                            bannerIsError = !res.data.ok
                        )
                    }
                    refreshDeviceInfo()
                }
                is SnApiResult.Error -> {
                    _uiState.update { it.copy(actionInProgress = null) }
                    handleAuthOrError(res)
                }
            }
        }
    }

    private fun runAction(label: String, call: suspend () -> SnApiResult<OperationMessage>) {
        viewModelScope.launch {
            _uiState.update { it.copy(actionInProgress = label, bannerMessage = null) }
            when (val res = call()) {
                is SnApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            actionInProgress = null,
                            bannerMessage = res.data.message,
                            bannerIsError = !res.data.ok
                        )
                    }
                    refreshDashboard()
                }
                is SnApiResult.Error -> {
                    _uiState.update { it.copy(actionInProgress = null) }
                    handleAuthOrError(res)
                }
            }
        }
    }

    // ---- Root ----

    fun refreshRoot() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val statusRes = api.getRootStatus()
            val permsRes = api.getRootPermissions()
            _uiState.update { state ->
                state.copy(
                    isLoading = false,
                    rootStatus = (statusRes as? SnApiResult.Success)?.data ?: state.rootStatus,
                    rootPermissions = (permsRes as? SnApiResult.Success)?.data?.first ?: state.rootPermissions,
                    rootLogs = (permsRes as? SnApiResult.Success)?.data?.second ?: state.rootLogs
                )
            }
            if (statusRes is SnApiResult.Error) handleAuthOrError(statusRes)
        }
    }

    fun verifyRoot() {
        viewModelScope.launch {
            _uiState.update { it.copy(actionInProgress = "Verifying SU binary (adb shell su -c id)...") }
            when (val res = api.verifyRoot()) {
                is SnApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            actionInProgress = null,
                            lastRootVerify = res.data,
                            bannerMessage = if (res.data.verified) "Root verified: ${res.data.rawOutput}" else "Root inactive: ${res.data.rawOutput}",
                            bannerIsError = !res.data.verified
                        )
                    }
                    refreshRoot()
                }
                is SnApiResult.Error -> {
                    _uiState.update { it.copy(actionInProgress = null) }
                    handleAuthOrError(res)
                }
            }
        }
    }

    fun setRootPermission(packageName: String, grant: Boolean) {
        viewModelScope.launch {
            val label = if (grant) "Granting root to $packageName..." else "Revoking root from $packageName..."
            _uiState.update { it.copy(actionInProgress = label) }
            when (val res = api.setRootPermission(packageName, grant)) {
                is SnApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            actionInProgress = null,
                            bannerMessage = res.data.message,
                            bannerIsError = !res.data.ok
                        )
                    }
                    refreshRoot()
                }
                is SnApiResult.Error -> {
                    _uiState.update { it.copy(actionInProgress = null) }
                    handleAuthOrError(res)
                }
            }
        }
    }

    // ---- Streaming & Remote Input ----

    fun startStreamSession() {
        viewModelScope.launch {
            _uiState.update { it.copy(actionInProgress = "Requesting WebRTC stream session...") }
            when (val res = api.createStreamSession()) {
                is SnApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            actionInProgress = null,
                            streamSession = res.data,
                            bannerMessage = res.data.error ?: if (res.data.active) "Live WebRTC session active." else "Stream inactive.",
                            bannerIsError = !res.data.active || res.data.error != null
                        )
                    }
                }
                is SnApiResult.Error -> {
                    _uiState.update { it.copy(actionInProgress = null) }
                    handleAuthOrError(res)
                }
            }
        }
    }

    fun refreshStreamStatus() {
        viewModelScope.launch {
            when (val res = api.getStreamStatus()) {
                is SnApiResult.Success -> _uiState.update { it.copy(streamSession = res.data) }
                is SnApiResult.Error -> if (res.code == "UNAUTHORIZED") handleAuthOrError(res)
            }
        }
    }

    fun sendRemoteInput(payload: RemoteInputPayload) {
        viewModelScope.launch {
            when (val res = api.sendInput(payload)) {
                is SnApiResult.Success -> {
                    if (!res.data.ok) {
                        setError("INPUT_FAILED", res.data.message.ifBlank { "Input rejected by backend." })
                    }
                }
                is SnApiResult.Error -> handleAuthOrError(res)
            }
        }
    }

    fun rotatePhone(orientation: String) {
        viewModelScope.launch {
            when (val res = api.rotateDevice(orientation)) {
                is SnApiResult.Success -> _uiState.update {
                    it.copy(bannerMessage = res.data.message, bannerIsError = !res.data.ok)
                }
                is SnApiResult.Error -> handleAuthOrError(res)
            }
        }
    }

    fun takeScreenshot() {
        viewModelScope.launch {
            when (val res = api.takeScreenshot()) {
                is SnApiResult.Success -> _uiState.update {
                    it.copy(bannerMessage = res.data.message, bannerIsError = !res.data.ok)
                }
                is SnApiResult.Error -> handleAuthOrError(res)
            }
        }
    }

    // ---- Files ----

    fun listFiles(dir: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            when (val res = api.listFiles(dir)) {
                is SnApiResult.Success -> _uiState.update {
                    it.copy(isLoading = false, currentFileDir = dir, files = res.data)
                }
                is SnApiResult.Error -> {
                    _uiState.update { it.copy(isLoading = false) }
                    handleAuthOrError(res)
                }
            }
        }
    }

    fun createFolder(name: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            when (val res = api.createFolder(_uiState.value.currentFileDir, name.trim())) {
                is SnApiResult.Success -> {
                    _uiState.update { it.copy(bannerMessage = res.data.message, bannerIsError = !res.data.ok) }
                    listFiles(_uiState.value.currentFileDir)
                }
                is SnApiResult.Error -> handleAuthOrError(res)
            }
        }
    }

    fun renameFile(path: String, newName: String) {
        if (newName.isBlank()) return
        viewModelScope.launch {
            when (val res = api.renameFile(path, newName.trim())) {
                is SnApiResult.Success -> {
                    _uiState.update { it.copy(bannerMessage = res.data.message, bannerIsError = !res.data.ok) }
                    listFiles(_uiState.value.currentFileDir)
                }
                is SnApiResult.Error -> handleAuthOrError(res)
            }
        }
    }

    fun deleteFile(path: String) {
        viewModelScope.launch {
            when (val res = api.deleteFile(path)) {
                is SnApiResult.Success -> {
                    _uiState.update { it.copy(bannerMessage = res.data.message, bannerIsError = !res.data.ok) }
                    listFiles(_uiState.value.currentFileDir)
                }
                is SnApiResult.Error -> handleAuthOrError(res)
            }
        }
    }

    fun uploadUri(uri: Uri, targetDir: String = _uiState.value.currentFileDir, autoInstallApk: Boolean = false) {
        viewModelScope.launch {
            _uiState.update { it.copy(actionInProgress = "Uploading file to cloud phone...") }
            val resolved = withContext(Dispatchers.IO) { readUriPayload(uri) }
            if (resolved == null) {
                _uiState.update { it.copy(actionInProgress = null) }
                setError("FILE_READ_ERROR", "Could not read selected file.")
                return@launch
            }
            val (name, mime, bytes) = resolved
            when (val res = api.uploadFile(targetDir, name, mime, bytes)) {
                is SnApiResult.Success -> {
                    if (autoInstallApk && name.endsWith(".apk", ignoreCase = true)) {
                        val remotePath = "${targetDir.trimEnd('/')}/$name"
                        installApk(remotePath)
                    } else {
                        _uiState.update {
                            it.copy(
                                actionInProgress = null,
                                bannerMessage = res.data.message,
                                bannerIsError = !res.data.ok
                            )
                        }
                        listFiles(targetDir)
                    }
                }
                is SnApiResult.Error -> {
                    _uiState.update { it.copy(actionInProgress = null) }
                    handleAuthOrError(res)
                }
            }
        }
    }

    fun downloadFileToCache(remotePath: String, fileName: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(actionInProgress = "Downloading $fileName...") }
            when (val res = api.downloadFile(remotePath)) {
                is SnApiResult.Success -> {
                    val saved = withContext(Dispatchers.IO) {
                        val target = java.io.File(getApplication<Application>().cacheDir, fileName.substringAfterLast('/'))
                        target.writeBytes(res.data)
                        target.absolutePath
                    }
                    _uiState.update {
                        it.copy(
                            actionInProgress = null,
                            bannerMessage = "Downloaded to app cache: ${saved.substringAfterLast('/')} (${res.data.size} bytes)",
                            bannerIsError = false
                        )
                    }
                }
                is SnApiResult.Error -> {
                    _uiState.update { it.copy(actionInProgress = null) }
                    handleAuthOrError(res)
                }
            }
        }
    }

    // ---- Apps ----

    fun refreshApps(includeSystem: Boolean = _uiState.value.includeSystemApps) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, includeSystemApps = includeSystem) }
            when (val res = api.listApps(includeSystem)) {
                is SnApiResult.Success -> _uiState.update { it.copy(isLoading = false, installedApps = res.data) }
                is SnApiResult.Error -> {
                    _uiState.update { it.copy(isLoading = false) }
                    handleAuthOrError(res)
                }
            }
        }
    }

    fun installApk(remoteApkPath: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(actionInProgress = "Installing APK...") }
            when (val res = api.installApkFromPath(remoteApkPath)) {
                is SnApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            actionInProgress = null,
                            bannerMessage = res.data.message,
                            bannerIsError = !res.data.ok
                        )
                    }
                    refreshApps()
                }
                is SnApiResult.Error -> {
                    _uiState.update { it.copy(actionInProgress = null) }
                    handleAuthOrError(res)
                }
            }
        }
    }

    fun launchApp(packageName: String) = runAppAction("Launching $packageName...") {
        api.launchApp(packageName)
    }

    fun forceStopApp(packageName: String) = runAppAction("Force stopping $packageName...") {
        api.forceStopApp(packageName)
    }

    fun clearAppData(packageName: String) = runAppAction("Clearing data for $packageName...") {
        api.clearAppData(packageName)
    }

    fun uninstallApp(packageName: String) = runAppAction("Uninstalling $packageName...") {
        api.uninstallApp(packageName)
    }

    private fun runAppAction(label: String, call: suspend () -> SnApiResult<OperationMessage>) {
        viewModelScope.launch {
            _uiState.update { it.copy(actionInProgress = label) }
            when (val res = call()) {
                is SnApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            actionInProgress = null,
                            bannerMessage = res.data.message,
                            bannerIsError = !res.data.ok
                        )
                    }
                    refreshApps()
                }
                is SnApiResult.Error -> {
                    _uiState.update { it.copy(actionInProgress = null) }
                    handleAuthOrError(res)
                }
            }
        }
    }

    private fun handleAuthOrError(error: SnApiResult.Error) {
        if (error.code == "UNAUTHORIZED") {
            pollingJob?.cancel()
            api.setToken(null)
            _uiState.update {
                it.copy(
                    isAuthenticated = false,
                    session = null,
                    bannerMessage = error.message,
                    bannerIsError = true,
                    lastErrorCode = error.code
                )
            }
        } else {
            setError(error.code, error.message)
        }
    }

    private fun setError(code: String, message: String) {
        _uiState.update {
            it.copy(
                bannerMessage = message,
                bannerIsError = true,
                lastErrorCode = code
            )
        }
    }

    private fun readUriPayload(uri: Uri): Triple<String, String, ByteArray>? {
        val resolver = getApplication<Application>().contentResolver
        var fileName = "upload.bin"
        resolver.query(uri, null, null, null, null)?.use { cursor ->
            val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (nameIndex >= 0 && cursor.moveToFirst()) {
                fileName = cursor.getString(nameIndex) ?: fileName
            }
        }
        val mime = resolver.getType(uri) ?: "application/octet-stream"
        val bytes = resolver.openInputStream(uri)?.use { it.readBytes() } ?: return null
        return Triple(fileName, mime, bytes)
    }

    companion object {
        private const val PREFS_NAME = "sn_cloud_phone_prefs"
        private const val KEY_SERVER_URL = "server_url"
    }
}
