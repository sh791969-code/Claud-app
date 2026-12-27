package com.example.local

import android.app.Application
import android.content.Context
import android.content.Intent
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.net.Uri
import android.provider.DocumentsContract
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.local.data.LocalActivityLogEntity
import com.example.local.data.LocalDeviceProfileEntity
import com.example.local.data.PinnedLocalAppEntity
import com.example.local.data.ProfileShortcutEntity
import com.example.local.data.SavedSafFolderEntity
import com.example.local.data.SnLocalDatabase
import com.example.local.data.SnLocalPreferences
import com.example.local.data.SnPreferencesStore
import com.example.local.system.LocalAppItem
import com.example.local.system.LocalAppManager
import com.example.local.system.LocalDeviceInspector
import com.example.local.system.LocalFileHelper
import com.example.local.system.LocalRootChecker
import com.example.local.system.LocalRootReport
import com.example.local.system.LocalTelemetrySnapshot
import com.example.local.system.LocalVirtualizationInspector
import com.example.local.system.SafFileEntry
import com.example.local.system.VirtualizationCompatibilityReport
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

enum class LocalNavDestination(val label: String) {
    PHONE("Phone"),
    PROFILES("Profiles"),
    APPS("Apps"),
    FILES("Files"),
    DEVICE_INFO("Monitor"),
    ROOT("Root"),
    SETTINGS("Settings"),
    DASHBOARD("Dashboard")
}

data class SafBreadcrumb(
    val documentId: String,
    val label: String
)

data class FileClipboardItem(
    val entry: SafFileEntry,
    val isMove: Boolean
)

data class SnLocalUiState(
    val destination: LocalNavDestination = LocalNavDestination.PHONE,
    val telemetry: LocalTelemetrySnapshot? = null,
    val virtualizationReport: VirtualizationCompatibilityReport? = null,
    val rootReport: LocalRootReport? = null,
    val isVerifyingRoot: Boolean = false,
    val installedApps: List<LocalAppItem> = emptyList(),
    val isLoadingApps: Boolean = false,
    val activeProfileId: Long? = null,
    val profileStorageSizes: Map<Long, Long> = emptyMap(),
    val activeTreeUri: Uri? = null,
    val activeTreeName: String = "",
    val safStack: List<SafBreadcrumb> = emptyList(),
    val safEntries: List<SafFileEntry> = emptyList(),
    val fileClipboard: FileClipboardItem? = null,
    val isLoadingFiles: Boolean = false,
    val torchEnabled: Boolean = false,
    val bannerMessage: String? = null,
    val bannerIsError: Boolean = false
)

class SnLocalViewModel(application: Application) : AndroidViewModel(application) {
    private val db = SnLocalDatabase.getInstance(application)
    private val logDao = db.activityLogDao()
    private val folderDao = db.savedFolderDao()
    private val pinnedDao = db.pinnedAppDao()
    private val profileDao = db.profileDao()
    private val shortcutDao = db.shortcutDao()
    private val prefsStore = SnPreferencesStore(application)

    val preferences: StateFlow<SnLocalPreferences> = prefsStore.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SnLocalPreferences())

    val activityLogs: StateFlow<List<LocalActivityLogEntity>> = logDao.observeRecentLogs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val savedFolders: StateFlow<List<SavedSafFolderEntity>> = folderDao.observeFolders()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val pinnedApps: StateFlow<List<PinnedLocalAppEntity>> = pinnedDao.observePinnedApps()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val profiles: StateFlow<List<LocalDeviceProfileEntity>> = profileDao.observeProfiles()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val allShortcuts: StateFlow<List<ProfileShortcutEntity>> = shortcutDao.observeAllShortcuts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _uiState = MutableStateFlow(SnLocalUiState())
    val uiState: StateFlow<SnLocalUiState> = _uiState.asStateFlow()

    private var metricsJob: Job? = null

    init {
        ensureDefaultProfile()
        refreshTelemetry()
        refreshVirtualizationReport()
        inspectRootPassively()
        refreshInstalledApps()
        startMetricsLoop()
        viewModelScope.launch {
            profiles.collect { list ->
                if (list.isNotEmpty()) {
                    val cur = _uiState.value.activeProfileId
                    if (cur == null || list.none { it.id == cur }) {
                        _uiState.update { it.copy(activeProfileId = list.first().id) }
                    }
                    recomputeProfileSizes(list)
                }
            }
        }
        viewModelScope.launch {
            preferences.collect { prefs ->
                if (prefs.autoRefreshMetrics) {
                    if (metricsJob?.isActive != true) startMetricsLoop()
                } else {
                    metricsJob?.cancel()
                }
            }
        }
    }

    private fun ensureDefaultProfile() {
        viewModelScope.launch(Dispatchers.IO) {
            if (profileDao.count() == 0) {
                val folderName = "profile_default"
                createProfileStorageDir(folderName)
                val id = profileDao.insert(
                    LocalDeviceProfileEntity(
                        name = "My Primary Profile",
                        wallpaperKey = "cobalt_glass",
                        gridColumns = 4,
                        showClockWidget = true,
                        showSystemWidget = true,
                        showDock = true,
                        storageFolderName = folderName,
                        isDefault = true
                    )
                )
                _uiState.update { it.copy(activeProfileId = id) }
            }
        }
    }

    private fun createProfileStorageDir(folderName: String): File {
        val dir = File(getApplication<Application>().filesDir, "profiles/$folderName")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    private fun recomputeProfileSizes(list: List<LocalDeviceProfileEntity>) {
        viewModelScope.launch(Dispatchers.IO) {
            val base = File(getApplication<Application>().filesDir, "profiles")
            val sizes = list.associate { p ->
                val dir = if (p.storageFolderName.isNotBlank()) File(base, p.storageFolderName) else File(base, "profile_${p.id}")
                p.id to LocalFileHelper.computeDirectorySizeBytes(dir)
            }
            _uiState.update { it.copy(profileStorageSizes = sizes) }
        }
    }

    private fun startMetricsLoop() {
        metricsJob?.cancel()
        metricsJob = viewModelScope.launch {
            while (isActive) {
                delay(5_000L)
                refreshTelemetry()
            }
        }
    }

    fun navigate(destination: LocalNavDestination) {
        _uiState.update { it.copy(destination = destination, bannerMessage = null) }
        when (destination) {
            LocalNavDestination.DASHBOARD, LocalNavDestination.DEVICE_INFO -> {
                refreshTelemetry()
                refreshVirtualizationReport()
            }
            LocalNavDestination.PROFILES -> refreshVirtualizationReport()
            LocalNavDestination.APPS, LocalNavDestination.PHONE -> {
                if (_uiState.value.installedApps.isEmpty()) refreshInstalledApps()
            }
            LocalNavDestination.ROOT -> {
                if (_uiState.value.rootReport == null) inspectRootPassively()
            }
            else -> Unit
        }
    }

    fun clearBanner() {
        _uiState.update { it.copy(bannerMessage = null) }
    }

    fun refreshTelemetry() {
        viewModelScope.launch(Dispatchers.IO) {
            val snap = LocalDeviceInspector.readSnapshot(getApplication())
            _uiState.update { it.copy(telemetry = snap) }
        }
    }

    fun refreshVirtualizationReport() {
        viewModelScope.launch(Dispatchers.IO) {
            val report = LocalVirtualizationInspector.inspect(getApplication())
            _uiState.update { it.copy(virtualizationReport = report) }
        }
    }

    // ---- Local Device Profiles ----

    fun selectProfile(profileId: Long, openPhone: Boolean = false) {
        _uiState.update {
            it.copy(
                activeProfileId = profileId,
                destination = if (openPhone) LocalNavDestination.PHONE else it.destination
            )
        }
    }

    fun createProfile(name: String, wallpaperKey: String, gridColumns: Int) {
        val cleanName = name.trim().ifBlank { "Local Profile" }
        viewModelScope.launch(Dispatchers.IO) {
            val folderName = "profile_${UUID.randomUUID().toString().take(8)}"
            createProfileStorageDir(folderName)
            val id = profileDao.insert(
                LocalDeviceProfileEntity(
                    name = cleanName,
                    wallpaperKey = wallpaperKey,
                    gridColumns = gridColumns.coerceIn(4, 5),
                    showClockWidget = true,
                    showSystemWidget = true,
                    showDock = true,
                    storageFolderName = folderName,
                    isDefault = false
                )
            )
            _uiState.update { it.copy(activeProfileId = id) }
            recordLog("PROFILES", "Created Profile", cleanName, "OK")
            setBanner("Created local profile '$cleanName'.", isError = false)
        }
    }

    fun updateProfile(profile: LocalDeviceProfileEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            profileDao.update(profile)
            recordLog("PROFILES", "Updated Profile", profile.name, "OK")
            setBanner("Saved settings for '${profile.name}'.", isError = false)
        }
    }

    fun deleteProfile(profile: LocalDeviceProfileEntity) {
        if (profile.isDefault) {
            setBanner("Default primary profile cannot be deleted.", isError = true)
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            shortcutDao.deleteForProfile(profile.id)
            profileDao.deleteById(profile.id)
            if (profile.storageFolderName.isNotBlank()) {
                val dir = File(getApplication<Application>().filesDir, "profiles/${profile.storageFolderName}")
                runCatching { dir.deleteRecursively() }
            }
            recordLog("PROFILES", "Deleted Profile", profile.name, "OK")
            setBanner("Deleted profile '${profile.name}'.", isError = false)
        }
    }

    fun clearProfileSandboxFiles(profile: LocalDeviceProfileEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            val folder = profile.storageFolderName.ifBlank { "profile_${profile.id}" }
            com.example.local.system.ProfileSandboxStorage.clearAll(getApplication(), folder)
            recomputeProfileSizes(profiles.value)
            recordLog("PROFILES", "Cleared Profile Files", profile.name, "OK")
            setBanner("Cleared isolated files for '${profile.name}'.", isError = false)
        }
    }

    fun refreshProfileStorageSizes() {
        recomputeProfileSizes(profiles.value)
    }

    fun addShortcutToActiveProfile(app: LocalAppItem, pageIndex: Int = 0, folderName: String? = null) {
        val profileId = _uiState.value.activeProfileId ?: profiles.value.firstOrNull()?.id ?: return
        viewModelScope.launch(Dispatchers.IO) {
            shortcutDao.insert(
                ProfileShortcutEntity(
                    profileId = profileId,
                    packageName = app.packageName,
                    label = app.label,
                    pageIndex = pageIndex.coerceIn(0, 1),
                    folderName = folderName?.trim()?.takeIf { it.isNotBlank() }
                )
            )
            val where = if (!folderName.isNullOrBlank()) "folder '$folderName'" else "page ${pageIndex + 1}"
            recordLog("PHONE", "Added Shortcut", "${app.label} → $where", "OK")
            setBanner("Added ${app.label} to $where.", isError = false)
        }
    }

    fun removeShortcut(shortcutId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            shortcutDao.deleteById(shortcutId)
        }
    }

    fun moveShortcut(shortcutId: Long, folderName: String?, pageIndex: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            shortcutDao.moveShortcut(shortcutId, folderName?.trim()?.takeIf { it.isNotBlank() }, pageIndex.coerceIn(0, 1))
        }
    }

    // ---- Quick Settings Torch ----

    fun toggleTorch() {
        val ctx = getApplication<Application>()
        val cm = ctx.getSystemService(Context.CAMERA_SERVICE) as? CameraManager ?: return
        runCatching {
            val camId = cm.cameraIdList.firstOrNull { id ->
                cm.getCameraCharacteristics(id).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            } ?: run {
                setBanner("No camera flash available on this device.", isError = true)
                return
            }
            val next = !_uiState.value.torchEnabled
            cm.setTorchMode(camId, next)
            _uiState.update { it.copy(torchEnabled = next) }
        }.onFailure {
            setBanner("Torch unavailable: ${it.message ?: "permission or hardware busy"}", isError = true)
        }
    }

    // ---- Root (Strictly Honest, Never Simulated) ----

    fun inspectRootPassively() {
        viewModelScope.launch(Dispatchers.IO) {
            val report = LocalRootChecker.inspectPassively(getApplication())
            _uiState.update { it.copy(rootReport = report) }
        }
    }

    fun verifyRootExplicitly() {
        viewModelScope.launch {
            _uiState.update { it.copy(isVerifyingRoot = true) }
            val report = withContext(Dispatchers.IO) {
                LocalRootChecker.verifyExplicitly(getApplication())
            }
            _uiState.update {
                it.copy(
                    isVerifyingRoot = false,
                    rootReport = report,
                    bannerMessage = report.rootState.label,
                    bannerIsError = report.rootState.name != "ROOT_ACTIVE"
                )
            }
            prefsStore.setLastRootSummary("${report.rootState.label} • ${report.verificationOutput}")
            recordLog("ROOT", "Root Verification", report.verificationOutput, report.rootState.label)
        }
    }

    // ---- Apps ----

    fun refreshInstalledApps(includeSystem: Boolean = preferences.value.showSystemApps) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingApps = true) }
            val apps = withContext(Dispatchers.IO) {
                LocalAppManager.loadInstalledApps(getApplication(), includeSystem)
            }
            _uiState.update { it.copy(isLoadingApps = false, installedApps = apps) }
        }
    }

    fun launchLocalApp(app: LocalAppItem) {
        val ok = LocalAppManager.launchApp(getApplication(), app.packageName)
        if (!ok) {
            setBanner("Could not launch ${app.label}.", isError = true)
        } else {
            recordLog("APPS", "Opened ${app.label}", app.packageName, "OK")
        }
    }

    fun launchPackage(packageName: String, label: String) {
        val ok = LocalAppManager.launchApp(getApplication(), packageName)
        if (!ok) {
            setBanner("App not available to launch: $label", isError = true)
        } else {
            recordLog("APPS", "Opened $label", packageName, "OK")
        }
    }

    fun openAppPermissions(app: LocalAppItem) {
        val ok = LocalAppManager.openAppPermissionsSettings(getApplication(), app.packageName)
        if (!ok) setBanner("Unable to open system settings for ${app.label}.", isError = true)
    }

    fun requestUninstall(app: LocalAppItem) {
        val ok = LocalAppManager.requestUninstall(getApplication(), app.packageName)
        if (ok) {
            recordLog("APPS", "Uninstall Prompt", app.packageName, "REQUESTED")
        } else {
            setBanner("Unable to open uninstall dialog.", isError = true)
        }
    }

    fun togglePinApp(app: LocalAppItem, currentlyPinned: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            if (currentlyPinned) {
                pinnedDao.unpin(app.packageName)
                recordLog("PHONE", "Unpinned ${app.label}", app.packageName, "OK")
            } else {
                pinnedDao.pin(PinnedLocalAppEntity(app.packageName, app.label, System.currentTimeMillis()))
                addShortcutToActiveProfile(app, pageIndex = 0, folderName = null)
            }
        }
    }

    fun openSystemSetting(action: String, title: String) {
        val ok = LocalAppManager.openSystemSetting(getApplication(), action)
        if (!ok) {
            setBanner("Setting screen unavailable on this device: $title", isError = true)
        } else {
            recordLog("SETTINGS", "Opened $title", action, "OK")
        }
    }

    // ---- SAF File Manager ----

    fun onFolderPicked(treeUri: Uri) {
        val ctx = getApplication<Application>()
        runCatching {
            val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            ctx.contentResolver.takePersistableUriPermission(treeUri, flags)
        }
        viewModelScope.launch(Dispatchers.IO) {
            val name = LocalFileHelper.resolveTreeDisplayName(ctx, treeUri)
            folderDao.upsert(SavedSafFolderEntity(treeUri.toString(), name, System.currentTimeMillis()))
            recordLog("FILES", "Added Folder", name, "OK")
            openSavedTree(treeUri, name)
        }
    }

    fun openSavedTree(treeUri: Uri, label: String) {
        val rootDocId = DocumentsContract.getTreeDocumentId(treeUri)
        _uiState.update {
            it.copy(
                activeTreeUri = treeUri,
                activeTreeName = label,
                safStack = listOf(SafBreadcrumb(rootDocId, label))
            )
        }
        loadSafChildren(treeUri, rootDocId)
    }

    fun removeSavedFolder(folder: SavedSafFolderEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            folderDao.delete(folder.uriString)
            if (_uiState.value.activeTreeUri?.toString() == folder.uriString) {
                _uiState.update { it.copy(activeTreeUri = null, safStack = emptyList(), safEntries = emptyList()) }
            }
            recordLog("FILES", "Removed Shortcut", folder.displayName, "OK")
        }
    }

    fun openSafFolder(entry: SafFileEntry) {
        val tree = _uiState.value.activeTreeUri ?: return
        _uiState.update { it.copy(safStack = it.safStack + SafBreadcrumb(entry.documentId, entry.name)) }
        loadSafChildren(tree, entry.documentId)
    }

    fun navigateSafUp() {
        val stack = _uiState.value.safStack
        val tree = _uiState.value.activeTreeUri ?: return
        if (stack.size <= 1) {
            _uiState.update { it.copy(activeTreeUri = null, safStack = emptyList(), safEntries = emptyList()) }
        } else {
            val next = stack.dropLast(1)
            _uiState.update { it.copy(safStack = next) }
            loadSafChildren(tree, next.last().documentId)
        }
    }

    fun refreshCurrentSafFolder() {
        val tree = _uiState.value.activeTreeUri ?: return
        val docId = _uiState.value.safStack.lastOrNull()?.documentId ?: return
        loadSafChildren(tree, docId)
    }

    private fun loadSafChildren(treeUri: Uri, parentDocId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingFiles = true) }
            val result = withContext(Dispatchers.IO) {
                runCatching { LocalFileHelper.listTreeChildren(getApplication(), treeUri, parentDocId) }
            }
            result.onSuccess { list ->
                _uiState.update { it.copy(isLoadingFiles = false, safEntries = list) }
            }.onFailure { err ->
                _uiState.update { it.copy(isLoadingFiles = false) }
                setBanner("Cannot read folder: ${err.message ?: "permission revoked"}", isError = true)
            }
        }
    }

    fun createSafFolder(name: String) {
        val tree = _uiState.value.activeTreeUri ?: return
        val parentDocId = _uiState.value.safStack.lastOrNull()?.documentId ?: return
        viewModelScope.launch(Dispatchers.IO) {
            val ok = LocalFileHelper.createSubfolder(getApplication(), tree, parentDocId, name)
            if (ok) {
                recordLog("FILES", "Created Folder", name, "OK")
                setBanner("Folder '$name' created.", isError = false)
                loadSafChildren(tree, parentDocId)
            } else {
                setBanner("Failed to create folder '$name'.", isError = true)
            }
        }
    }

    fun stageFileClipboard(entry: SafFileEntry, isMove: Boolean) {
        if (entry.isDirectory) {
            setBanner("Copy/Move currently supports individual files.", isError = true)
            return
        }
        _uiState.update { it.copy(fileClipboard = FileClipboardItem(entry, isMove)) }
        setBanner("${if (isMove) "Ready to move" else "Copied"} '${entry.name}'. Open target folder and tap Paste.", isError = false)
    }

    fun clearFileClipboard() {
        _uiState.update { it.copy(fileClipboard = null) }
    }

    fun pasteClipboardHere() {
        val item = _uiState.value.fileClipboard ?: return
        val tree = _uiState.value.activeTreeUri ?: run {
            setBanner("Open a destination folder first.", isError = true)
            return
        }
        val parentDocId = _uiState.value.safStack.lastOrNull()?.documentId ?: return
        viewModelScope.launch(Dispatchers.IO) {
            val ok = if (item.isMove) {
                LocalFileHelper.moveFileToFolder(getApplication(), item.entry, tree, parentDocId)
            } else {
                LocalFileHelper.copyFileToFolder(getApplication(), item.entry, tree, parentDocId)
            }
            if (ok) {
                val verb = if (item.isMove) "Moved" else "Copied"
                recordLog("FILES", "$verb File", item.entry.name, "OK")
                _uiState.update { it.copy(fileClipboard = null) }
                setBanner("$verb '${item.entry.name}' successfully.", isError = false)
                loadSafChildren(tree, parentDocId)
            } else {
                setBanner("Paste failed. Check folder write permission.", isError = true)
            }
        }
    }

    fun renameSafEntry(entry: SafFileEntry, newName: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val ok = LocalFileHelper.renameDocument(getApplication(), entry.uri, newName)
            if (ok) {
                recordLog("FILES", "Renamed File", "${entry.name} → $newName", "OK")
                setBanner("Renamed to $newName.", isError = false)
                refreshCurrentSafFolder()
            } else {
                setBanner("Could not rename ${entry.name}.", isError = true)
            }
        }
    }

    fun deleteSafEntry(entry: SafFileEntry) {
        viewModelScope.launch(Dispatchers.IO) {
            val ok = LocalFileHelper.deleteDocument(getApplication(), entry.uri)
            if (ok) {
                recordLog("FILES", "Deleted ${if (entry.isDirectory) "Folder" else "File"}", entry.name, "OK")
                setBanner("Deleted ${entry.name}.", isError = false)
                refreshCurrentSafFolder()
            } else {
                setBanner("Could not delete ${entry.name}.", isError = true)
            }
        }
    }

    fun shareSafFile(entry: SafFileEntry) {
        val ok = LocalFileHelper.shareFile(getApplication(), entry)
        if (!ok) setBanner("No app available to share ${entry.name}.", isError = true)
    }

    fun openSafFile(entry: SafFileEntry) {
        if (entry.name.endsWith(".apk", ignoreCase = true)) {
            installApkFromUri(entry.uri, entry.name)
            return
        }
        val ok = LocalFileHelper.openFile(getApplication(), entry)
        if (!ok) setBanner("No app available to open ${entry.name}.", isError = true)
    }

    fun installApkFromUri(uri: Uri, displayName: String = "app.apk") {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                LocalFileHelper.launchApkInstaller(getApplication(), uri, displayName)
            }
            result.onSuccess {
                recordLog("APK", "Opened Package Installer", displayName, "OK")
                setBanner("Opened Android package installer for $displayName.", isError = false)
            }.onFailure { err ->
                recordLog("APK", "APK Install Error", displayName, "FAILED")
                setBanner("APK install error: ${err.message ?: "unknown error"}", isError = true)
            }
        }
    }

    // ---- DataStore Preferences ----

    fun updateDeviceLabel(label: String) {
        viewModelScope.launch {
            prefsStore.setCustomDeviceLabel(label)
            recordLog("SETTINGS", "Updated Device Label", label.ifBlank { "Default" }, "OK")
            setBanner("Saved local device label offline.", isError = false)
        }
    }

    fun setCompactDashboard(enabled: Boolean) {
        viewModelScope.launch { prefsStore.setCompactDashboard(enabled) }
    }

    fun setBlueGlowEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsStore.setBlueGlowEnabled(enabled) }
    }

    fun setAutoRefreshMetrics(enabled: Boolean) {
        viewModelScope.launch { prefsStore.setAutoRefreshMetrics(enabled) }
    }

    fun setShowSystemApps(enabled: Boolean) {
        viewModelScope.launch {
            prefsStore.setShowSystemApps(enabled)
            refreshInstalledApps(enabled)
        }
    }

    fun clearActivityLogs() {
        viewModelScope.launch(Dispatchers.IO) {
            logDao.clearAll()
            setBanner("Local activity history cleared.", isError = false)
        }
    }

    private fun recordLog(category: String, title: String, detail: String, status: String) {
        viewModelScope.launch(Dispatchers.IO) {
            logDao.insert(
                LocalActivityLogEntity(
                    timestampMs = System.currentTimeMillis(),
                    category = category,
                    title = title,
                    detail = detail.take(240),
                    status = status
                )
            )
        }
    }

    private fun setBanner(message: String, isError: Boolean) {
        _uiState.update { it.copy(bannerMessage = message, bannerIsError = isError) }
    }
}
