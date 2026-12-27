package com.example.local.system

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import java.io.File

data class VirtualizationCompatibilityReport(
    val hostModel: String,
    val hostAndroidVersion: String,
    val hostSdkInt: Int,
    val primaryAbi: String,
    val isArm64: Boolean,
    val kvmDeviceExists: Boolean,
    val kvmAccessible: Boolean,
    val avfFeatureDeclared: Boolean,
    val managesVmPermissionGranted: Boolean,
    val android14ImageFound: Boolean,
    val localEngineReady: Boolean,
    val statusHeadline: String,
    val honestExplanation: String
)

/**
 * Performs real hardware & OS checks for local Android 14 virtualization compatibility.
 * Never fakes KVM access, AVF permission, or an Android 14 guest OS.
 */
object LocalVirtualizationInspector {
    fun inspect(context: Context): VirtualizationCompatibilityReport {
        val pm = context.packageManager
        val primaryAbi = Build.SUPPORTED_ABIS.firstOrNull().orEmpty()
        val isArm64 = primaryAbi.contains("arm64", ignoreCase = true)

        val kvmFile = File("/dev/kvm")
        val kvmExists = runCatching { kvmFile.exists() }.getOrDefault(false)
        val kvmAccessible = runCatching { kvmFile.canRead() && kvmFile.canWrite() }.getOrDefault(false)

        val avfFeature = if (Build.VERSION.SDK_INT >= 34) {
            pm.hasSystemFeature("android.software.virtualization_framework")
        } else {
            false
        }

        val manageVmPerm = if (Build.VERSION.SDK_INT >= 34) {
            context.checkSelfPermission("android.permission.MANAGE_VIRTUAL_MACHINE") ==
                PackageManager.PERMISSION_GRANTED
        } else {
            false
        }

        // Check if user placed any local Android 14 guest image inside app-scoped vm_images dir
        val vmDir = File(context.filesDir, "vm_images")
        val android14ImageFound = vmDir.exists() && vmDir.listFiles().orEmpty().any {
            it.isFile && it.length() > 1024L * 1024L &&
                (it.name.contains("android14", ignoreCase = true) ||
                    it.name.contains("api34", ignoreCase = true) ||
                    it.name.endsWith(".img", ignoreCase = true))
        }

        val engineReady = (kvmAccessible || (avfFeature && manageVmPerm)) && android14ImageFound

        val headline = when {
            engineReady -> "COMPATIBLE ENGINE DETECTED"
            kvmExists && !kvmAccessible -> "KVM EXISTS — RESTRICTED BY OS"
            avfFeature && !manageVmPerm -> "AVF PRESENT — PRIVILEGED PERMISSION REQUIRED"
            else -> "ANDROID 14 VM UNAVAILABLE ON HOST"
        }

        val explanation = when {
            engineReady ->
                "Host reports hardware virtualization access and a local guest image file."
            kvmExists && !kvmAccessible ->
                "Your kernel exposes /dev/kvm, but standard apps cannot open it without system privilege or root access. Local Profiles run on host Android ${Build.VERSION.RELEASE}."
            avfFeature && !manageVmPerm ->
                "This device advertises Android Virtualization Framework (AVF), but MANAGE_VIRTUAL_MACHINE is restricted by Android to privileged/system apps. Android 14 cannot be booted by a normal APK here."
            else ->
                "No accessible local hypervisor (KVM/AVF) or Android 14 image was detected. Only host Android ${Build.VERSION.RELEASE} (${Build.MODEL}) runs natively; Local Profiles organize shortcuts and separate SN app storage."
        }

        return VirtualizationCompatibilityReport(
            hostModel = "${Build.MANUFACTURER.replaceFirstChar { it.uppercase() }} ${Build.MODEL}",
            hostAndroidVersion = Build.VERSION.RELEASE,
            hostSdkInt = Build.VERSION.SDK_INT,
            primaryAbi = primaryAbi.ifBlank { "Unknown" },
            isArm64 = isArm64,
            kvmDeviceExists = kvmExists,
            kvmAccessible = kvmAccessible,
            avfFeatureDeclared = avfFeature,
            managesVmPermissionGranted = manageVmPerm,
            android14ImageFound = android14ImageFound,
            localEngineReady = engineReady,
            statusHeadline = headline,
            honestExplanation = explanation
        )
    }
}
