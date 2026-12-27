package com.example.local.system

/**
 * Built-in apps that execute 100% inside the Cloud Phone UI without leaving the app
 * or launching any host Android Activity.
 */
enum class InternalCloudApp(
    val packageId: String,
    val label: String
) {
    SETTINGS("sn.internal.settings", "Settings"),
    FILES("sn.internal.files", "Files"),
    NOTES("sn.internal.notes", "Notes"),
    CALCULATOR("sn.internal.calculator", "Calculator"),
    DEVICE_INFO("sn.internal.monitor", "Monitor"),
    ROOT_CHECK("sn.internal.root", "Root Check"),
    PROFILES("sn.internal.profiles", "Profiles");

    companion object {
        fun fromPackage(packageName: String): InternalCloudApp? =
            entries.firstOrNull { it.packageId == packageName }
    }
}

/**
 * Strict isolation decision for every click inside Cloud Phone.
 * Never returns a host-app redirect outcome.
 */
sealed class CloudAppLaunchOutcome {
    data class OpenInternal(val app: InternalCloudApp) : CloudAppLaunchOutcome()
    data class NotSupported(
        val appName: String,
        val packageName: String,
        val reason: String
    ) : CloudAppLaunchOutcome()
}

object CloudPhoneIsolationPolicy {
    fun resolveLaunch(packageName: String, label: String): CloudAppLaunchOutcome {
        val internal = InternalCloudApp.fromPackage(packageName)
        if (internal != null) {
            return CloudAppLaunchOutcome.OpenInternal(internal)
        }
        val cleanName = label.ifBlank { packageName }
        val reason = when (packageName) {
            "sn.internal.dialer" ->
                "Cellular calling requires direct host modem hardware. To keep Cloud Phone isolated, the host Dialer app will not be opened."
            "sn.internal.browser" ->
                "No isolated sandbox browser engine is bundled in this offline local build. Your host browser will not be opened."
            else ->
                "\"$cleanName\" ($packageName) is an external Android app. This local device environment does not have an active hardware-virtualized guest OS to run separate APK processes inside Cloud Phone. To preserve isolation, it will NOT be launched on your host phone."
        }
        return CloudAppLaunchOutcome.NotSupported(
            appName = cleanName,
            packageName = packageName,
            reason = reason
        )
    }

    fun clampBrightness(value: Int): Int = value.coerceIn(25, 100)
    fun clampGridColumns(value: Int): Int = value.coerceIn(4, 5)
}
