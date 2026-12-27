package com.example

import com.example.local.system.CloudAppLaunchOutcome
import com.example.local.system.CloudPhoneIsolationPolicy
import com.example.local.system.InternalCloudApp
import com.example.local.system.ProfileSandboxStorage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CloudPhoneIsolationTest {

    @Test
    fun allInternalAppsOpenInternally() {
        InternalCloudApp.entries.forEach { internal ->
            val outcome = CloudPhoneIsolationPolicy.resolveLaunch(internal.packageId, internal.label)
            assertTrue(
                "Expected ${internal.label} to open internally",
                outcome is CloudAppLaunchOutcome.OpenInternal && outcome.app == internal
            )
        }
    }

    @Test
    fun externalAppsAndDockServicesNeverRedirectToHost() {
        val blockedCases = listOf(
            "com.android.chrome" to "Chrome",
            "com.whatsapp" to "WhatsApp",
            "com.facebook.katana" to "Facebook",
            "com.google.android.youtube" to "YouTube",
            "sn.internal.dialer" to "Phone",
            "sn.internal.browser" to "Browser"
        )
        blockedCases.forEach { (pkg, label) ->
            val outcome = CloudPhoneIsolationPolicy.resolveLaunch(pkg, label)
            assertTrue(
                "Expected $pkg to be blocked with NotSupported instead of redirecting to host",
                outcome is CloudAppLaunchOutcome.NotSupported
            )
            val ns = outcome as CloudAppLaunchOutcome.NotSupported
            assertEquals(pkg, ns.packageName)
            assertTrue(ns.reason.isNotBlank())
        }
    }

    @Test
    fun brightnessAndGridClampingWork() {
        assertEquals(25, CloudPhoneIsolationPolicy.clampBrightness(0))
        assertEquals(70, CloudPhoneIsolationPolicy.clampBrightness(70))
        assertEquals(100, CloudPhoneIsolationPolicy.clampBrightness(140))

        assertEquals(4, CloudPhoneIsolationPolicy.clampGridColumns(2))
        assertEquals(5, CloudPhoneIsolationPolicy.clampGridColumns(5))
        assertEquals(5, CloudPhoneIsolationPolicy.clampGridColumns(9))
    }

    @Test
    fun sandboxSanitizeBlocksTraversal() {
        val cleaned = ProfileSandboxStorage.sanitizeSegment("../../etc/passwd")
        assertFalse(cleaned.contains(".."))
        assertFalse(cleaned.contains("/"))
        assertFalse(cleaned.contains("\\"))
        assertTrue(cleaned.isNotBlank())
    }
}
