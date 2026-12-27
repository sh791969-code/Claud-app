package com.example.platform

enum class ProviderType(val label: String) {
    REMOTE_CLOUD("Remote KVM Cloud Provider"),
    LOCAL_ANDROID("Local Android Device (No VPS)"),
    EXTERNAL("External Compute Provider")
}

enum class VirtualPhoneState(val label: String) {
    ONLINE("ONLINE"),
    OFFLINE("OFFLINE"),
    STARTING("STARTING"),
    STOPPING("STOPPING"),
    ERROR("ERROR");

    companion object {
        fun fromRaw(raw: String): VirtualPhoneState = when (raw.uppercase()) {
            "ONLINE", "RUNNING" -> ONLINE
            "STARTING", "BOOTING" -> STARTING
            "STOPPING" -> STOPPING
            "ERROR", "FAILED", "KVM_UNAVAILABLE" -> ERROR
            else -> OFFLINE
        }
    }
}

data class ComputeCapacity(
    val hostCpuCores: Int,
    val hostRamTotalMb: Long,
    val hostRamAvailableMb: Long,
    val hostDiskTotalGb: Double,
    val hostDiskAvailableGb: Double,
    val kvmAvailable: Boolean,
    val supportedAndroidVersions: List<String>,
    val supportedResolutions: List<String>,
    val supportedDensities: List<Int>
)

data class VirtualPhoneRecord(
    val id: String,
    val name: String,
    val androidVersion: String,
    val status: VirtualPhoneState,
    val ramMb: Int,
    val cpuCores: Int,
    val storageGb: Int,
    val resolution: String,
    val densityDpi: Int,
    val rootEnabled: Boolean,
    val magiskEnabled: Boolean,
    val rootVerified: Boolean,
    val magiskInstalled: Boolean,
    val wallpaperKey: String,
    val uptimeSeconds: Long = 0L,
    val cpuPercent: Double = 0.0,
    val ramUsedMb: Long = 0L,
    val networkStatus: String = "OFFLINE",
    val streamUrl: String? = null,
    val errorDetail: String? = null
)

data class CreatePhoneSpec(
    val name: String,
    val androidVersion: String,
    val ramMb: Int,
    val cpuCores: Int,
    val storageGb: Int,
    val resolution: String,
    val densityDpi: Int,
    val rootEnabled: Boolean,
    val magiskEnabled: Boolean,
    val wallpaperKey: String
)

data class ProviderResult<out T>(
    val data: T? = null,
    val errorCode: String? = null,
    val errorMessage: String? = null
) {
    val isSuccess: Boolean get() = errorCode == null
    companion object {
        fun <T> ok(value: T): ProviderResult<T> = ProviderResult(data = value)
        fun <T> fail(code: String, message: String): ProviderResult<T> =
            ProviderResult(errorCode = code, errorMessage = message)
    }
}

/**
 * Modular provider abstraction for SN CLOUD PHONE.
 * Supports Remote KVM Cloud Virtualization, compatible Local Android mode,
 * and future external virtualization compute providers.
 */
interface VirtualDeviceProvider {
    val type: ProviderType
    val isConnected: Boolean

    suspend fun getCapacity(): ProviderResult<ComputeCapacity>
    suspend fun listDevices(): ProviderResult<List<VirtualPhoneRecord>>
    suspend fun createDevice(spec: CreatePhoneSpec): ProviderResult<VirtualPhoneRecord>
    suspend fun deleteDevice(deviceId: String): ProviderResult<String>
    suspend fun startDevice(deviceId: String): ProviderResult<String>
    suspend fun stopDevice(deviceId: String): ProviderResult<String>
    suspend fun restartDevice(deviceId: String): ProviderResult<String>
    suspend fun cloneDevice(deviceId: String, newName: String): ProviderResult<VirtualPhoneRecord>
    suspend fun renameDevice(deviceId: String, newName: String): ProviderResult<String>
    suspend fun verifyRoot(deviceId: String): ProviderResult<Pair<Boolean, String>>
    suspend fun sendInput(
        deviceId: String,
        action: String,
        x: Int? = null,
        y: Int? = null,
        x2: Int? = null,
        y2: Int? = null,
        text: String? = null,
        keyCode: String? = null
    ): ProviderResult<Boolean>
}
