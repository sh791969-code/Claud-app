package com.example.sncloud

sealed class SnApiResult<out T> {
    data class Success<T>(val data: T) : SnApiResult<T>()
    data class Error(
        val code: String,
        val message: String,
        val httpStatus: Int? = null
    ) : SnApiResult<Nothing>()
}

enum class SnNavTab(val label: String) {
    DASHBOARD("Dashboard"),
    PHONE("Phone"),
    ROOT("Root"),
    FILES("Files"),
    APPS("Apps"),
    MONITOR("Monitor"),
    SETTINGS("Settings")
}

data class AuthSession(
    val username: String,
    val role: String,
    val expiresAt: String,
    val token: String? = null
)

data class DeviceStatus(
    val deviceName: String,
    val androidVersion: String,
    val online: Boolean,
    val emulatorStatus: String,
    val bootCompleted: Boolean,
    val rootActive: Boolean,
    val magiskInstalled: Boolean,
    val suAvailable: Boolean,
    val networkStatus: String,
    val uptimeSeconds: Long,
    val lastBootTime: String?,
    val adbConnected: Boolean,
    val kvmAvailable: Boolean,
    val errorDetail: String? = null
)

data class DeviceInfo(
    val deviceName: String,
    val androidVersion: String,
    val resolution: String,
    val densityDpi: Int,
    val orientation: String,
    val ramMb: Int,
    val cpuCores: Int,
    val storageGb: Int,
    val supportedResolutions: List<String> = emptyList(),
    val supportedDensities: List<Int> = emptyList(),
    val avdName: String = ""
)

data class DeviceMetrics(
    val cpuPercent: Double,
    val ramUsedMb: Long,
    val ramTotalMb: Long,
    val ramAvailableMb: Long,
    val diskUsedGb: Double,
    val diskTotalGb: Double,
    val diskAvailableGb: Double,
    val networkRxKb: Long,
    val networkTxKb: Long,
    val emulatorStatus: String,
    val bootStatus: String,
    val uptimeSeconds: Long,
    val rootStatus: String,
    val timestamp: String
)

data class RootStatus(
    val rootActive: Boolean,
    val magiskInstalled: Boolean,
    val suAvailable: Boolean,
    val rootAccessGranted: Boolean,
    val lastVerifiedAt: String?,
    val rawOutput: String?
)

data class RootVerifyResult(
    val verified: Boolean,
    val rawOutput: String,
    val command: String,
    val checkedAt: String
)

data class RootPermissionEntry(
    val packageName: String,
    val appName: String,
    val granted: Boolean,
    val updatedAt: String
)

data class RootLogEntry(
    val id: String,
    val timestamp: String,
    val action: String,
    val target: String,
    val status: String,
    val detail: String
)

data class StreamSession(
    val sessionId: String,
    val active: Boolean,
    val streamUrl: String?,
    val signalingUrl: String?,
    val protocol: String,
    val error: String? = null
)

data class RemoteFileEntry(
    val name: String,
    val path: String,
    val isDirectory: Boolean,
    val sizeBytes: Long,
    val modifiedAt: String
)

data class InstalledAppEntry(
    val packageName: String,
    val appName: String,
    val versionName: String,
    val isSystem: Boolean
)

data class DeviceSettingsUpdate(
    val deviceName: String? = null,
    val resolution: String? = null,
    val densityDpi: Int? = null,
    val orientation: String? = null,
    val ramMb: Int? = null,
    val cpuCores: Int? = null,
    val storageGb: Int? = null
)

data class OperationMessage(
    val ok: Boolean,
    val message: String
)

data class RemoteInputPayload(
    val action: String,
    val x: Int? = null,
    val y: Int? = null,
    val x2: Int? = null,
    val y2: Int? = null,
    val durationMs: Int? = null,
    val text: String? = null,
    val keyCode: String? = null
)
