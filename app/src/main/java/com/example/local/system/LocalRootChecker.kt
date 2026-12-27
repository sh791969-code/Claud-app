package com.example.local.system

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader
import java.util.concurrent.TimeUnit

enum class LocalRootState(val label: String) {
    ROOT_NOT_AVAILABLE("ROOT NOT AVAILABLE"),
    SU_FOUND_UNVERIFIED("SU FOUND — NOT VERIFIED"),
    ROOT_DENIED("ROOT DENIED"),
    ROOT_ACTIVE("ROOT ACTIVE (UID 0)")
}

data class LocalRootReport(
    val rootState: LocalRootState,
    val suBinaryFound: Boolean,
    val suBinaryPath: String?,
    val magiskInstalled: Boolean,
    val magiskPackage: String?,
    val testKeysBuild: Boolean,
    val verificationOutput: String,
    val checkedAtMs: Long
)

object LocalRootChecker {
    private val KNOWN_SU_PATHS = listOf(
        "/system/bin/su",
        "/system/xbin/su",
        "/sbin/su",
        "/su/bin/su",
        "/data/local/su",
        "/data/local/xbin/su",
        "/data/local/bin/su",
        "/vendor/bin/su",
        "/system/sd/xbin/su"
    )

    private val KNOWN_MAGISK_PACKAGES = listOf(
        "com.topjohnwu.magisk",
        "io.github.vvb2060.magisk",
        "io.github.huskydg.magisk"
    )

    /**
     * Passive local inspection (never triggers a superuser popup until user explicitly taps Verify).
     */
    fun inspectPassively(context: Context): LocalRootReport {
        val suPath = KNOWN_SU_PATHS.firstOrNull { path ->
            runCatching { File(path).exists() }.getOrDefault(false)
        }
        val magiskPkg = findMagiskPackage(context)
        val testKeys = Build.TAGS?.contains("test-keys") == true

        val state = if (suPath != null) {
            LocalRootState.SU_FOUND_UNVERIFIED
        } else {
            LocalRootState.ROOT_NOT_AVAILABLE
        }

        val summary = when {
            suPath != null -> "Found su binary at $suPath. Tap Verify Root to check uid=0 authorization."
            magiskPkg != null -> "Magisk app detected ($magiskPkg), but su binary is not accessible."
            else -> "No su binary or Magisk installation detected. This device is not rooted."
        }

        return LocalRootReport(
            rootState = state,
            suBinaryFound = suPath != null,
            suBinaryPath = suPath,
            magiskInstalled = magiskPkg != null,
            magiskPackage = magiskPkg,
            testKeysBuild = testKeys,
            verificationOutput = summary,
            checkedAtMs = System.currentTimeMillis()
        )
    }

    /**
     * Explicit user-triggered root verification running fixed `su -c id` with strict timeout.
     * Never executes user-supplied shell commands and never simulates root.
     */
    fun verifyExplicitly(context: Context): LocalRootReport {
        val base = inspectPassively(context)
        val binary = base.suBinaryPath ?: return base.copy(
            rootState = LocalRootState.ROOT_NOT_AVAILABLE,
            verificationOutput = "ROOT NOT AVAILABLE: no su binary present on this device.",
            checkedAtMs = System.currentTimeMillis()
        )

        var process: Process? = null
        return try {
            process = ProcessBuilder(binary, "-c", "id")
                .redirectErrorStream(true)
                .start()
            val finished = process.waitFor(5, TimeUnit.SECONDS)
            if (!finished) {
                process.destroyForcibly()
                return base.copy(
                    rootState = LocalRootState.ROOT_DENIED,
                    verificationOutput = "Root request timed out or was dismissed by superuser manager.",
                    checkedAtMs = System.currentTimeMillis()
                )
            }
            val output = BufferedReader(InputStreamReader(process.inputStream)).use { it.readText() }.trim()
            val isUidZero = process.exitValue() == 0 && output.contains("uid=0(root)")
            base.copy(
                rootState = if (isUidZero) LocalRootState.ROOT_ACTIVE else LocalRootState.ROOT_DENIED,
                verificationOutput = output.ifBlank { "Exit code ${process.exitValue()} (permission denied)." },
                checkedAtMs = System.currentTimeMillis()
            )
        } catch (e: Exception) {
            base.copy(
                rootState = LocalRootState.ROOT_DENIED,
                verificationOutput = "Verification failed: ${e.message ?: "permission denied"}",
                checkedAtMs = System.currentTimeMillis()
            )
        } finally {
            process?.destroy()
        }
    }

    private fun findMagiskPackage(context: Context): String? {
        val pm = context.packageManager
        return KNOWN_MAGISK_PACKAGES.firstOrNull { pkg ->
            runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    pm.getPackageInfo(pkg, PackageManager.PackageInfoFlags.of(0))
                } else {
                    @Suppress("DEPRECATION")
                    pm.getPackageInfo(pkg, 0)
                }
                true
            }.getOrDefault(false)
        }
    }
}
