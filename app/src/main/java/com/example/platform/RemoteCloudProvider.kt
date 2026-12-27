package com.example.platform

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.ConnectException
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URL
import java.net.UnknownHostException

/**
 * Connects strictly to a real SN CLOUD PHONE FastAPI multi-device KVM backend.
 * Never fabricates devices, ONLINE status, root status, or resource metrics.
 */
class RemoteCloudProvider : VirtualDeviceProvider {
    override val type: ProviderType = ProviderType.REMOTE_CLOUD

    @Volatile
    private var baseUrl: String = ""

    @Volatile
    private var bearerToken: String? = null

    override val isConnected: Boolean
        get() = baseUrl.isNotBlank() && !bearerToken.isNullOrBlank()

    fun configure(serverUrl: String) {
        val trimmed = serverUrl.trim().trimEnd('/')
        baseUrl = if (trimmed.isEmpty()) "" else if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            trimmed
        } else {
            "https://$trimmed"
        }
    }

    fun getServerUrl(): String = baseUrl

    fun clearSession() {
        bearerToken = null
    }

    suspend fun login(username: String, password: String): ProviderResult<String> {
        val body = JSONObject().put("username", username.trim()).put("password", password)
        return request("POST", "/api/auth/login", body, auth = false) { json ->
            val token = json.optString("access_token")
            if (token.isNotBlank()) bearerToken = token
            json.optString("username", username.trim())
        }
    }

    suspend fun logout() {
        if (isConnected) {
            request("POST", "/api/auth/logout", JSONObject(), auth = true) { true }
        }
        bearerToken = null
    }

    override suspend fun getCapacity(): ProviderResult<ComputeCapacity> {
        return request("GET", "/api/provider/capacity", null, auth = true) { j ->
            ComputeCapacity(
                hostCpuCores = j.optInt("host_cpu_cores", 0),
                hostRamTotalMb = j.optLong("host_ram_total_mb", 0L),
                hostRamAvailableMb = j.optLong("host_ram_available_mb", 0L),
                hostDiskTotalGb = j.optDouble("host_disk_total_gb", 0.0),
                hostDiskAvailableGb = j.optDouble("host_disk_available_gb", 0.0),
                kvmAvailable = j.optBoolean("kvm_available", false),
                supportedAndroidVersions = j.optJSONArray("supported_android_versions").toStrList(),
                supportedResolutions = j.optJSONArray("supported_resolutions").toStrList(),
                supportedDensities = j.optJSONArray("supported_densities").toIntList()
            )
        }
    }

    override suspend fun listDevices(): ProviderResult<List<VirtualPhoneRecord>> {
        return request("GET", "/api/devices", null, auth = true) { j ->
            val arr = j.optJSONArray("devices") ?: JSONArray()
            buildList {
                for (i in 0 until arr.length()) {
                    arr.optJSONObject(i)?.let { add(parseDevice(it)) }
                }
            }
        }
    }

    override suspend fun createDevice(spec: CreatePhoneSpec): ProviderResult<VirtualPhoneRecord> {
        val body = JSONObject()
            .put("name", spec.name.trim())
            .put("android_version", spec.androidVersion)
            .put("ram_mb", spec.ramMb)
            .put("cpu_cores", spec.cpuCores)
            .put("storage_gb", spec.storageGb)
            .put("resolution", spec.resolution)
            .put("density_dpi", spec.densityDpi)
            .put("root_enabled", spec.rootEnabled)
            .put("magisk_enabled", spec.magiskEnabled)
            .put("wallpaper_key", spec.wallpaperKey)
        return request("POST", "/api/devices", body, auth = true) { j ->
            parseDevice(j.optJSONObject("device") ?: j)
        }
    }

    override suspend fun deleteDevice(deviceId: String): ProviderResult<String> =
        request("DELETE", "/api/devices/$deviceId", null, auth = true) { j -> j.optString("message", "Device deleted.") }

    override suspend fun startDevice(deviceId: String): ProviderResult<String> =
        request("POST", "/api/devices/$deviceId/start", JSONObject(), auth = true) { j -> j.optString("message", "Device start requested.") }

    override suspend fun stopDevice(deviceId: String): ProviderResult<String> =
        request("POST", "/api/devices/$deviceId/stop", JSONObject(), auth = true) { j -> j.optString("message", "Device stop requested.") }

    override suspend fun restartDevice(deviceId: String): ProviderResult<String> =
        request("POST", "/api/devices/$deviceId/restart", JSONObject(), auth = true) { j -> j.optString("message", "Device restart requested.") }

    override suspend fun cloneDevice(deviceId: String, newName: String): ProviderResult<VirtualPhoneRecord> =
        request("POST", "/api/devices/$deviceId/clone", JSONObject().put("name", newName.trim()), auth = true) { j ->
            parseDevice(j.optJSONObject("device") ?: j)
        }

    override suspend fun renameDevice(deviceId: String, newName: String): ProviderResult<String> =
        request("POST", "/api/devices/$deviceId/rename", JSONObject().put("name", newName.trim()), auth = true) { j ->
            j.optString("message", "Device renamed.")
        }

    override suspend fun verifyRoot(deviceId: String): ProviderResult<Pair<Boolean, String>> =
        request("GET", "/api/devices/$deviceId/root/verify", null, auth = true) { j ->
            j.optBoolean("verified", false) to j.optString("raw_output", "")
        }

    override suspend fun sendInput(
        deviceId: String,
        action: String,
        x: Int?,
        y: Int?,
        x2: Int?,
        y2: Int?,
        text: String?,
        keyCode: String?
    ): ProviderResult<Boolean> {
        val body = JSONObject().apply {
            put("action", action)
            x?.let { put("x", it) }
            y?.let { put("y", it) }
            x2?.let { put("x2", it) }
            y2?.let { put("y2", it) }
            text?.let { put("text", it) }
            keyCode?.let { put("key_code", it) }
        }
        return request("POST", "/api/devices/$deviceId/input", body, auth = true) { j ->
            j.optBoolean("ok", false)
        }
    }

    private fun parseDevice(j: JSONObject): VirtualPhoneRecord = VirtualPhoneRecord(
        id = j.optString("id"),
        name = j.optString("name", "SN Cloud Phone"),
        androidVersion = j.optString("android_version", "Android 14"),
        status = VirtualPhoneState.fromRaw(j.optString("status", "OFFLINE")),
        ramMb = j.optInt("ram_mb", 4096),
        cpuCores = j.optInt("cpu_cores", 4),
        storageGb = j.optInt("storage_gb", 32),
        resolution = j.optString("resolution", "1080x2400"),
        densityDpi = j.optInt("density_dpi", 420),
        rootEnabled = j.optBoolean("root_enabled", false),
        magiskEnabled = j.optBoolean("magisk_enabled", false),
        rootVerified = j.optBoolean("root_verified", false),
        magiskInstalled = j.optBoolean("magisk_installed", false),
        wallpaperKey = j.optString("wallpaper_key", "ocean_dark"),
        uptimeSeconds = j.optLong("uptime_seconds", 0L),
        cpuPercent = j.optDouble("cpu_percent", 0.0),
        ramUsedMb = j.optLong("ram_used_mb", 0L),
        networkStatus = j.optString("network_status", "OFFLINE"),
        streamUrl = j.optString("stream_url").ifBlank { null },
        errorDetail = j.optString("error_detail").ifBlank { null }
    )

    private suspend fun <T> request(
        method: String,
        path: String,
        body: JSONObject?,
        auth: Boolean,
        parser: (JSONObject) -> T
    ): ProviderResult<T> = withContext(Dispatchers.IO) {
        if (baseUrl.isBlank()) {
            return@withContext ProviderResult.fail("NO_PROVIDER", "No compute provider URL configured.")
        }
        if (auth && bearerToken.isNullOrBlank()) {
            return@withContext ProviderResult.fail("UNAUTHORIZED", "Sign in to your compute provider first.")
        }
        var conn: HttpURLConnection? = null
        try {
            conn = (URL("$baseUrl$path").openConnection() as HttpURLConnection).apply {
                requestMethod = method
                connectTimeout = 8_000
                readTimeout = 20_000
                setRequestProperty("Accept", "application/json")
                if (auth && !bearerToken.isNullOrBlank()) {
                    setRequestProperty("Authorization", "Bearer $bearerToken")
                }
                if (body != null && method in listOf("POST", "PUT", "PATCH")) {
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                    outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
                }
            }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val text = stream?.let { BufferedReader(InputStreamReader(it, Charsets.UTF_8)).use(BufferedReader::readText) }.orEmpty()
            if (code in 200..299) {
                val json = if (text.isBlank()) JSONObject() else JSONObject(text)
                ProviderResult.ok(parser(json))
            } else {
                val errDetail = runCatching { JSONObject(text).optString("detail") }.getOrNull()
                ProviderResult.fail(
                    code = if (code == 401 || code == 403) "UNAUTHORIZED" else "HTTP_$code",
                    message = errDetail?.takeIf { it.isNotBlank() } ?: "Provider returned HTTP $code."
                )
            }
        } catch (e: UnknownHostException) {
            ProviderResult.fail("SERVER_OFFLINE", "Cannot reach compute provider host.")
        } catch (e: ConnectException) {
            ProviderResult.fail("SERVER_OFFLINE", "Connection refused by compute provider.")
        } catch (e: SocketTimeoutException) {
            ProviderResult.fail("NETWORK_TIMEOUT", "Compute provider timed out.")
        } catch (e: Exception) {
            ProviderResult.fail("NETWORK_ERROR", e.message ?: "Network error.")
        } finally {
            conn?.disconnect()
        }
    }

    private fun JSONArray?.toStrList(): List<String> {
        if (this == null) return emptyList()
        return buildList { for (i in 0 until length()) optString(i).takeIf { it.isNotBlank() }?.let(::add) }
    }

    private fun JSONArray?.toIntList(): List<Int> {
        if (this == null) return emptyList()
        return buildList { for (i in 0 until length()) add(optInt(i)) }
    }
}
