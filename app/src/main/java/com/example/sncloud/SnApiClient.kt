package com.example.sncloud

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.DataOutputStream
import java.io.IOException
import java.io.InputStreamReader
import java.net.ConnectException
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URL
import java.net.URLEncoder
import java.net.UnknownHostException
import java.util.UUID

class SnApiClient {
    @Volatile
    private var baseUrl: String = ""

    @Volatile
    private var bearerToken: String? = null

    fun configure(serverUrl: String) {
        baseUrl = normalizeBaseUrl(serverUrl)
    }

    fun getBaseUrl(): String = baseUrl

    fun setToken(token: String?) {
        bearerToken = token?.takeIf { it.isNotBlank() }
    }

    fun hasToken(): Boolean = !bearerToken.isNullOrBlank()

    fun isValidServerUrl(raw: String): Boolean {
        val cleaned = raw.trim()
        if (cleaned.isEmpty()) return false
        return try {
            val url = URL(if (cleaned.startsWith("http://") || cleaned.startsWith("https://")) cleaned else "https://$cleaned")
            (url.protocol == "https" || url.protocol == "http") && url.host.isNotBlank()
        } catch (_: Exception) {
            false
        }
    }

    fun isSecureUrl(raw: String): Boolean {
        return normalizeBaseUrl(raw).startsWith("https://")
    }

    fun normalizeBaseUrl(raw: String): String {
        val trimmed = raw.trim().trimEnd('/')
        if (trimmed.isEmpty()) return ""
        return if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            trimmed
        } else {
            "https://$trimmed"
        }
    }

    // ---- Auth ----

    suspend fun login(username: String, password: String): SnApiResult<AuthSession> {
        val body = JSONObject()
            .put("username", username.trim())
            .put("password", password)
        return requestJson("POST", "/api/auth/login", body, requiresAuth = false) { json ->
            val token = json.optString("access_token").ifBlank { json.optString("token") }
            if (token.isNotBlank()) {
                bearerToken = token
            }
            AuthSession(
                username = json.optString("username", username.trim()),
                role = json.optString("role", "owner"),
                expiresAt = json.optString("expires_at", ""),
                token = token.ifBlank { null }
            )
        }
    }

    suspend fun logout(): SnApiResult<OperationMessage> {
        val result = requestJson("POST", "/api/auth/logout", JSONObject(), requiresAuth = true) { json ->
            OperationMessage(ok = json.optBoolean("ok", true), message = json.optString("message", "Signed out"))
        }
        bearerToken = null
        return result
    }

    suspend fun checkSession(): SnApiResult<AuthSession> {
        return requestJson("GET", "/api/auth/session", null, requiresAuth = true) { json ->
            AuthSession(
                username = json.optString("username", "owner"),
                role = json.optString("role", "owner"),
                expiresAt = json.optString("expires_at", "")
            )
        }
    }

    // ---- Device ----

    suspend fun getDeviceStatus(): SnApiResult<DeviceStatus> {
        return requestJson("GET", "/api/device/status", null, requiresAuth = true) { json ->
            DeviceStatus(
                deviceName = json.optString("device_name", "SN Pixel Cloud"),
                androidVersion = json.optString("android_version", "Android 14"),
                online = json.optBoolean("online", false),
                emulatorStatus = json.optString("emulator_status", "STOPPED"),
                bootCompleted = json.optBoolean("boot_completed", false),
                rootActive = json.optBoolean("root_active", false),
                magiskInstalled = json.optBoolean("magisk_installed", false),
                suAvailable = json.optBoolean("su_available", false),
                networkStatus = json.optString("network_status", "DISCONNECTED"),
                uptimeSeconds = json.optLong("uptime_seconds", 0L),
                lastBootTime = json.optString("last_boot_time").ifBlank { null },
                adbConnected = json.optBoolean("adb_connected", false),
                kvmAvailable = json.optBoolean("kvm_available", false),
                errorDetail = json.optString("error_detail").ifBlank { null }
            )
        }
    }

    suspend fun getDeviceInfo(): SnApiResult<DeviceInfo> {
        return requestJson("GET", "/api/device/info", null, requiresAuth = true) { json ->
            DeviceInfo(
                deviceName = json.optString("device_name", "SN Pixel Cloud"),
                androidVersion = json.optString("android_version", "Android 14"),
                resolution = json.optString("resolution", ""),
                densityDpi = json.optInt("density_dpi", 0),
                orientation = json.optString("orientation", "portrait"),
                ramMb = json.optInt("ram_mb", 0),
                cpuCores = json.optInt("cpu_cores", 0),
                storageGb = json.optInt("storage_gb", 0),
                supportedResolutions = json.optJSONArray("supported_resolutions").toStringList(),
                supportedDensities = json.optJSONArray("supported_densities").toIntList(),
                avdName = json.optString("avd_name", "")
            )
        }
    }

    suspend fun startDevice(): SnApiResult<OperationMessage> = deviceAction("/api/device/start")
    suspend fun stopDevice(): SnApiResult<OperationMessage> = deviceAction("/api/device/stop")
    suspend fun restartDevice(): SnApiResult<OperationMessage> = deviceAction("/api/device/restart")

    suspend fun updateDeviceSettings(update: DeviceSettingsUpdate): SnApiResult<OperationMessage> {
        val body = JSONObject().apply {
            update.deviceName?.let { put("device_name", it) }
            update.resolution?.let { put("resolution", it) }
            update.densityDpi?.let { put("density_dpi", it) }
            update.orientation?.let { put("orientation", it) }
            update.ramMb?.let { put("ram_mb", it) }
            update.cpuCores?.let { put("cpu_cores", it) }
            update.storageGb?.let { put("storage_gb", it) }
        }
        return requestJson("POST", "/api/device/settings", body, requiresAuth = true) { json ->
            OperationMessage(ok = json.optBoolean("ok", true), message = json.optString("message", "Settings updated"))
        }
    }

    private suspend fun deviceAction(path: String): SnApiResult<OperationMessage> {
        return requestJson("POST", path, JSONObject(), requiresAuth = true) { json ->
            OperationMessage(ok = json.optBoolean("ok", false), message = json.optString("message", "Done"))
        }
    }

    // ---- Monitoring ----

    suspend fun getMetrics(): SnApiResult<DeviceMetrics> {
        return requestJson("GET", "/api/device/metrics", null, requiresAuth = true) { json ->
            DeviceMetrics(
                cpuPercent = json.optDouble("cpu_percent", 0.0),
                ramUsedMb = json.optLong("ram_used_mb", 0L),
                ramTotalMb = json.optLong("ram_total_mb", 0L),
                ramAvailableMb = json.optLong("ram_available_mb", 0L),
                diskUsedGb = json.optDouble("disk_used_gb", 0.0),
                diskTotalGb = json.optDouble("disk_total_gb", 0.0),
                diskAvailableGb = json.optDouble("disk_available_gb", 0.0),
                networkRxKb = json.optLong("network_rx_kb", 0L),
                networkTxKb = json.optLong("network_tx_kb", 0L),
                emulatorStatus = json.optString("emulator_status", "STOPPED"),
                bootStatus = json.optString("boot_status", "NOT_BOOTED"),
                uptimeSeconds = json.optLong("uptime_seconds", 0L),
                rootStatus = json.optString("root_status", "INACTIVE"),
                timestamp = json.optString("timestamp", "")
            )
        }
    }

    // ---- Root ----

    suspend fun getRootStatus(): SnApiResult<RootStatus> {
        return requestJson("GET", "/api/root/status", null, requiresAuth = true) { json ->
            RootStatus(
                rootActive = json.optBoolean("root_active", false),
                magiskInstalled = json.optBoolean("magisk_installed", false),
                suAvailable = json.optBoolean("su_available", false),
                rootAccessGranted = json.optBoolean("root_access_granted", false),
                lastVerifiedAt = json.optString("last_verified_at").ifBlank { null },
                rawOutput = json.optString("raw_output").ifBlank { null }
            )
        }
    }

    suspend fun verifyRoot(): SnApiResult<RootVerifyResult> {
        return requestJson("GET", "/api/root/verify", null, requiresAuth = true) { json ->
            RootVerifyResult(
                verified = json.optBoolean("verified", false),
                rawOutput = json.optString("raw_output", ""),
                command = json.optString("command", "adb shell su -c id"),
                checkedAt = json.optString("checked_at", "")
            )
        }
    }

    suspend fun getRootPermissions(): SnApiResult<Pair<List<RootPermissionEntry>, List<RootLogEntry>>> {
        return requestJson("GET", "/api/root/permissions", null, requiresAuth = true) { json ->
            val permsArr = json.optJSONArray("permissions") ?: JSONArray()
            val perms = buildList {
                for (i in 0 until permsArr.length()) {
                    val item = permsArr.optJSONObject(i) ?: continue
                    add(
                        RootPermissionEntry(
                            packageName = item.optString("package_name"),
                            appName = item.optString("app_name", item.optString("package_name")),
                            granted = item.optBoolean("granted", false),
                            updatedAt = item.optString("updated_at", "")
                        )
                    )
                }
            }
            val logsArr = json.optJSONArray("logs") ?: JSONArray()
            val logs = buildList {
                for (i in 0 until logsArr.length()) {
                    val item = logsArr.optJSONObject(i) ?: continue
                    add(
                        RootLogEntry(
                            id = item.optString("id", "$i"),
                            timestamp = item.optString("timestamp", ""),
                            action = item.optString("action", ""),
                            target = item.optString("target", ""),
                            status = item.optString("status", ""),
                            detail = item.optString("detail", "")
                        )
                    )
                }
            }
            perms to logs
        }
    }

    suspend fun setRootPermission(packageName: String, grant: Boolean): SnApiResult<OperationMessage> {
        val path = if (grant) "/api/root/permissions/grant" else "/api/root/permissions/revoke"
        val body = JSONObject().put("package_name", packageName)
        return requestJson("POST", path, body, requiresAuth = true) { json ->
            OperationMessage(ok = json.optBoolean("ok", false), message = json.optString("message", ""))
        }
    }

    // ---- Streaming & Remote Input ----

    suspend fun createStreamSession(): SnApiResult<StreamSession> {
        return requestJson("POST", "/api/stream/session", JSONObject(), requiresAuth = true) { json ->
            StreamSession(
                sessionId = json.optString("session_id", ""),
                active = json.optBoolean("active", false),
                streamUrl = json.optString("stream_url").ifBlank { null },
                signalingUrl = json.optString("signaling_url").ifBlank { null },
                protocol = json.optString("protocol", "webrtc"),
                error = json.optString("error").ifBlank { null }
            )
        }
    }

    suspend fun getStreamStatus(): SnApiResult<StreamSession> {
        return requestJson("GET", "/api/stream/status", null, requiresAuth = true) { json ->
            StreamSession(
                sessionId = json.optString("session_id", ""),
                active = json.optBoolean("active", false),
                streamUrl = json.optString("stream_url").ifBlank { null },
                signalingUrl = json.optString("signaling_url").ifBlank { null },
                protocol = json.optString("protocol", "webrtc"),
                error = json.optString("error").ifBlank { null }
            )
        }
    }

    suspend fun sendInput(payload: RemoteInputPayload): SnApiResult<OperationMessage> {
        val body = JSONObject().apply {
            put("action", payload.action)
            payload.x?.let { put("x", it) }
            payload.y?.let { put("y", it) }
            payload.x2?.let { put("x2", it) }
            payload.y2?.let { put("y2", it) }
            payload.durationMs?.let { put("duration_ms", it) }
            payload.text?.let { put("text", it) }
            payload.keyCode?.let { put("key_code", it) }
        }
        return requestJson("POST", "/api/device/input", body, requiresAuth = true) { json ->
            OperationMessage(ok = json.optBoolean("ok", false), message = json.optString("message", ""))
        }
    }

    suspend fun rotateDevice(orientation: String): SnApiResult<OperationMessage> {
        val body = JSONObject().put("orientation", orientation)
        return requestJson("POST", "/api/device/rotate", body, requiresAuth = true) { json ->
            OperationMessage(ok = json.optBoolean("ok", false), message = json.optString("message", ""))
        }
    }

    suspend fun takeScreenshot(): SnApiResult<OperationMessage> {
        return requestJson("POST", "/api/device/screenshot", JSONObject(), requiresAuth = true) { json ->
            OperationMessage(ok = json.optBoolean("ok", false), message = json.optString("message", "Screenshot saved"))
        }
    }

    // ---- Files ----

    suspend fun listFiles(directory: String): SnApiResult<List<RemoteFileEntry>> {
        val encoded = URLEncoder.encode(directory, "UTF-8")
        return requestJson("GET", "/api/files?path=$encoded", null, requiresAuth = true) { json ->
            val arr = json.optJSONArray("files") ?: JSONArray()
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    add(
                        RemoteFileEntry(
                            name = obj.optString("name"),
                            path = obj.optString("path"),
                            isDirectory = obj.optBoolean("is_directory", false),
                            sizeBytes = obj.optLong("size_bytes", 0L),
                            modifiedAt = obj.optString("modified_at", "")
                        )
                    )
                }
            }
        }
    }

    suspend fun createFolder(parentPath: String, folderName: String): SnApiResult<OperationMessage> {
        val body = JSONObject().put("path", parentPath).put("name", folderName)
        return requestJson("POST", "/api/files/mkdir", body, requiresAuth = true) { json ->
            OperationMessage(ok = json.optBoolean("ok", false), message = json.optString("message", ""))
        }
    }

    suspend fun renameFile(path: String, newName: String): SnApiResult<OperationMessage> {
        val body = JSONObject().put("path", path).put("new_name", newName)
        return requestJson("POST", "/api/files/rename", body, requiresAuth = true) { json ->
            OperationMessage(ok = json.optBoolean("ok", false), message = json.optString("message", ""))
        }
    }

    suspend fun deleteFile(path: String): SnApiResult<OperationMessage> {
        val encoded = URLEncoder.encode(path, "UTF-8")
        return requestJson("DELETE", "/api/files?path=$encoded", null, requiresAuth = true) { json ->
            OperationMessage(ok = json.optBoolean("ok", false), message = json.optString("message", ""))
        }
    }

    suspend fun uploadFile(
        targetDir: String,
        fileName: String,
        mimeType: String,
        bytes: ByteArray
    ): SnApiResult<OperationMessage> = withContext(Dispatchers.IO) {
        if (baseUrl.isBlank()) {
            return@withContext SnApiResult.Error("SERVER_OFFLINE", "Server URL is not configured.")
        }
        val boundary = "----SnCloudBoundary${UUID.randomUUID().toString().replace("-", "")}"
        val encodedDir = URLEncoder.encode(targetDir, "UTF-8")
        var conn: HttpURLConnection? = null
        try {
            conn = (URL("$baseUrl/api/files/upload?path=$encodedDir").openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                connectTimeout = 10_000
                readTimeout = 30_000
                setRequestProperty("Content-Type", "multipart/form-data; boundary=$boundary")
                bearerToken?.let { setRequestProperty("Authorization", "Bearer $it") }
            }
            DataOutputStream(conn.outputStream).use { out ->
                out.writeBytes("--$boundary\r\n")
                out.writeBytes("Content-Disposition: form-data; name=\"file\"; filename=\"${sanitizeHeaderName(fileName)}\"\r\n")
                out.writeBytes("Content-Type: $mimeType\r\n\r\n")
                out.write(bytes)
                out.writeBytes("\r\n--$boundary--\r\n")
                out.flush()
            }
            parseResponse(conn) { json ->
                OperationMessage(ok = json.optBoolean("ok", true), message = json.optString("message", "File uploaded"))
            }
        } catch (e: Exception) {
            mapException(e)
        } finally {
            conn?.disconnect()
        }
    }

    suspend fun downloadFile(remotePath: String): SnApiResult<ByteArray> = withContext(Dispatchers.IO) {
        if (baseUrl.isBlank()) {
            return@withContext SnApiResult.Error("SERVER_OFFLINE", "Server URL is not configured.")
        }
        val encoded = URLEncoder.encode(remotePath, "UTF-8")
        var conn: HttpURLConnection? = null
        try {
            conn = (URL("$baseUrl/api/files/download?path=$encoded").openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 10_000
                readTimeout = 30_000
                bearerToken?.let { setRequestProperty("Authorization", "Bearer $it") }
            }
            val status = conn.responseCode
            if (status in 200..299) {
                SnApiResult.Success(conn.inputStream.use { it.readBytes() })
            } else {
                val errBody = conn.errorStream?.bufferedReader()?.use(BufferedReader::readText).orEmpty()
                parseError(status, errBody)
            }
        } catch (e: Exception) {
            mapException(e)
        } finally {
            conn?.disconnect()
        }
    }

    // ---- Apps ----

    suspend fun listApps(includeSystem: Boolean = false): SnApiResult<List<InstalledAppEntry>> {
        return requestJson("GET", "/api/apps?include_system=$includeSystem", null, requiresAuth = true) { json ->
            val arr = json.optJSONArray("apps") ?: JSONArray()
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    add(
                        InstalledAppEntry(
                            packageName = obj.optString("package_name"),
                            appName = obj.optString("app_name", obj.optString("package_name")),
                            versionName = obj.optString("version_name", ""),
                            isSystem = obj.optBoolean("is_system", false)
                        )
                    )
                }
            }
        }
    }

    suspend fun installApkFromPath(remoteApkPath: String): SnApiResult<OperationMessage> {
        val body = JSONObject().put("apk_path", remoteApkPath)
        return requestJson("POST", "/api/apps/install", body, requiresAuth = true) { json ->
            OperationMessage(ok = json.optBoolean("ok", false), message = json.optString("message", ""))
        }
    }

    suspend fun uninstallApp(packageName: String): SnApiResult<OperationMessage> {
        val body = JSONObject().put("package_name", packageName)
        return requestJson("POST", "/api/apps/uninstall", body, requiresAuth = true) { json ->
            OperationMessage(ok = json.optBoolean("ok", false), message = json.optString("message", ""))
        }
    }

    suspend fun launchApp(packageName: String): SnApiResult<OperationMessage> {
        val body = JSONObject().put("package_name", packageName)
        return requestJson("POST", "/api/apps/launch", body, requiresAuth = true) { json ->
            OperationMessage(ok = json.optBoolean("ok", false), message = json.optString("message", ""))
        }
    }

    suspend fun forceStopApp(packageName: String): SnApiResult<OperationMessage> {
        val body = JSONObject().put("package_name", packageName)
        return requestJson("POST", "/api/apps/force-stop", body, requiresAuth = true) { json ->
            OperationMessage(ok = json.optBoolean("ok", false), message = json.optString("message", ""))
        }
    }

    suspend fun clearAppData(packageName: String): SnApiResult<OperationMessage> {
        val body = JSONObject().put("package_name", packageName)
        return requestJson("POST", "/api/apps/clear-data", body, requiresAuth = true) { json ->
            OperationMessage(ok = json.optBoolean("ok", false), message = json.optString("message", ""))
        }
    }

    // ---- Low-level HTTP helpers ----

    private suspend fun <T> requestJson(
        method: String,
        path: String,
        body: JSONObject?,
        requiresAuth: Boolean,
        parser: (JSONObject) -> T
    ): SnApiResult<T> = withContext(Dispatchers.IO) {
        if (baseUrl.isBlank()) {
            return@withContext SnApiResult.Error("SERVER_OFFLINE", "Enter your SN Cloud Phone VPS server URL first.")
        }
        if (requiresAuth && bearerToken.isNullOrBlank()) {
            return@withContext SnApiResult.Error("UNAUTHORIZED", "Please sign in as the owner first.", 401)
        }
        var conn: HttpURLConnection? = null
        try {
            val url = URL("$baseUrl$path")
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = method
                connectTimeout = 8_000
                readTimeout = 20_000
                setRequestProperty("Accept", "application/json")
                if (requiresAuth && !bearerToken.isNullOrBlank()) {
                    setRequestProperty("Authorization", "Bearer $bearerToken")
                }
                if (body != null && method in listOf("POST", "PUT", "PATCH")) {
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                    outputStream.use { out ->
                        out.write(body.toString().toByteArray(Charsets.UTF_8))
                    }
                }
            }
            parseResponse(conn, parser)
        } catch (e: Exception) {
            mapException(e)
        } finally {
            conn?.disconnect()
        }
    }

    private fun <T> parseResponse(conn: HttpURLConnection, parser: (JSONObject) -> T): SnApiResult<T> {
        val status = conn.responseCode
        val stream = if (status in 200..299) conn.inputStream else conn.errorStream
        val text = stream?.let { s ->
            BufferedReader(InputStreamReader(s, Charsets.UTF_8)).use { it.readText() }
        }.orEmpty()

        return if (status in 200..299) {
            try {
                val json = if (text.isBlank()) JSONObject() else JSONObject(text)
                SnApiResult.Success(parser(json))
            } catch (e: Exception) {
                SnApiResult.Error("INVALID_RESPONSE", "Server returned malformed JSON.", status)
            }
        } else {
            parseError(status, text)
        }
    }

    private fun parseError(status: Int, body: String): SnApiResult.Error {
        val parsed = runCatching { JSONObject(body) }.getOrNull()
        val serverCode = parsed?.optString("code")?.takeIf { it.isNotBlank() }
        val detail = parsed?.optString("detail")?.takeIf { it.isNotBlank() }
            ?: parsed?.optString("message")?.takeIf { it.isNotBlank() }
        val code = serverCode ?: when (status) {
            401, 403 -> "UNAUTHORIZED"
            404 -> "ENDPOINT_NOT_FOUND"
            507 -> "STORAGE_FULL"
            503 -> "SERVER_OFFLINE"
            else -> "HTTP_$status"
        }
        val message = detail ?: when (status) {
            401 -> "Authentication failed. Check owner credentials."
            403 -> "Access denied."
            404 -> "Endpoint not found on server."
            429 -> "Too many requests. Please wait and retry."
            503 -> "Backend service or Android emulator is unavailable."
            else -> "Server request failed (HTTP $status)."
        }
        return SnApiResult.Error(code = code, message = message, httpStatus = status)
    }

    private fun mapException(e: Exception): SnApiResult.Error {
        return when (e) {
            is UnknownHostException -> SnApiResult.Error("SERVER_OFFLINE", "Cannot resolve server host. Check VPS URL and internet.")
            is ConnectException -> SnApiResult.Error("SERVER_OFFLINE", "Connection refused. Is the FastAPI backend running?")
            is SocketTimeoutException -> SnApiResult.Error("NETWORK_FAILURE", "Server request timed out.")
            is IOException -> SnApiResult.Error("NETWORK_FAILURE", e.message ?: "Network communication failed.")
            else -> SnApiResult.Error("NETWORK_FAILURE", e.message ?: "Unexpected network error.")
        }
    }

    private fun sanitizeHeaderName(name: String): String {
        return name.replace("\"", "_").replace("\r", "_").replace("\n", "_")
    }

    private fun JSONArray?.toStringList(): List<String> {
        if (this == null) return emptyList()
        return buildList {
            for (i in 0 until length()) {
                val item = optString(i)
                if (item.isNotBlank()) add(item)
            }
        }
    }

    private fun JSONArray?.toIntList(): List<Int> {
        if (this == null) return emptyList()
        return buildList {
            for (i in 0 until length()) {
                add(optInt(i))
            }
        }
    }
}
