package com.example

import com.example.data.model.AppAccessMode
import com.example.data.model.AppConfigDoc
import com.example.data.model.CloudPhoneEntity
import com.example.data.model.CountryCatalog
import com.example.data.model.DeviceBrand
import com.example.data.model.DeviceCatalog
import com.example.data.model.KeyApprovalStatus
import com.example.data.model.PerformanceProfile
import com.example.data.model.VirtualAppId
import com.example.util.DeviceKeyManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun `device catalog provides infinix and realme android 14 profiles`() {
        val infinix = DeviceCatalog.forBrand(DeviceBrand.INFINIX)
        val realme = DeviceCatalog.forBrand(DeviceBrand.REALME)

        assertTrue(infinix.isNotEmpty())
        assertTrue(realme.isNotEmpty())
        assertEquals("Android 14", DeviceBrand.INFINIX.androidVersion)
        assertEquals("Android 14", DeviceBrand.REALME.androidVersion)
        assertEquals("XOS 14.5", DeviceBrand.INFINIX.osSkin)
        assertEquals("Realme UI 5.0", DeviceBrand.REALME.osSkin)
    }

    @Test
    fun `batch creation bounds and mini desktop limits are 1 to 5`() {
        assertEquals(1, DeviceCatalog.MIN_BATCH_COUNT)
        assertEquals(5, DeviceCatalog.MAX_BATCH_COUNT)
        assertEquals(5, DeviceCatalog.MAX_ACTIVE_MINI_DESKTOPS)
    }

    @Test
    fun `performance profile and virtual app lookups default safely`() {
        assertEquals(120, PerformanceProfile.fromId("SMOOTH_120").refreshRateHz)
        assertEquals(PerformanceProfile.SMOOTH_120, PerformanceProfile.fromId("unknown"))
        assertEquals(VirtualAppId.HOME, VirtualAppId.fromId("unknown"))
        assertEquals(VirtualAppId.PLAY_STORE, VirtualAppId.fromId("play_store"))
        assertEquals(VirtualAppId.MESSAGES, VirtualAppId.fromId("messages"))
        assertTrue(DeviceCatalog.playStoreCatalog.isNotEmpty())
    }

    @Test
    fun `cloud phone entity defaults mirror sync enabled with null clone metadata`() {
        val phone = CloudPhoneEntity(
            name = "Infinix Note 40 #1",
            brand = DeviceBrand.INFINIX.id,
            modelId = "infinix_note_40_pro",
            modelName = "Infinix Note 40 Pro+ 5G",
            androidVersion = "Android 14",
            osSkin = "XOS 14.5"
        )
        assertTrue(phone.isMirrorSyncEnabled)
        assertNull(phone.syncGroupId)
        assertNull(phone.clonedFromPhoneId)
        assertEquals("Bangladesh", phone.countryName)
        assertEquals("🇧🇩", phone.countryFlag)
    }

    @Test
    fun `country catalog never exposes international and formats valid country numbers and otps`() {
        assertTrue(CountryCatalog.countries.isNotEmpty())
        CountryCatalog.countries.forEach { country ->
            assertFalse(country.name.contains("International", ignoreCase = true))
            assertFalse(country.name.contains("Global", ignoreCase = true))
            assertTrue(country.flag.isNotBlank())
            assertTrue(country.dialCode.startsWith("+"))
            assertTrue(country.ranges.isNotEmpty())
            val range = country.ranges.first()
            val generated = CountryCatalog.generatePhoneNumber(country, range)
            val digitsOnly = generated.filter { it.isDigit() }
            assertTrue(generated.startsWith(country.dialCode))
            assertTrue(digitsOnly.contains(range.prefixDigits))
        }

        // Legacy or unknown country codes map cleanly to Bangladesh instead of International
        val fallback = CountryCatalog.findByCode("INTERNATIONAL")
        assertEquals("BD", fallback.code)
        assertEquals("Bangladesh", fallback.name)
        assertEquals("🇧🇩", fallback.flag)

        val otp = CountryCatalog.generateOtpCode()
        assertEquals(6, otp.length)
        assertTrue(otp.all { it.isDigit() })
    }

    @Test
    fun `device key generator produces unique valid format keys per device`() {
        val key1 = DeviceKeyManager.generateUniqueKey("device_A")
        val key2 = DeviceKeyManager.generateUniqueKey("device_B")
        assertNotEquals(key1, key2)
        assertTrue(key1.startsWith("SKB-"))
        assertTrue(key2.startsWith("SKB-"))
        assertTrue(DeviceKeyManager.isValidKeyFormat(key1))
        assertTrue(DeviceKeyManager.isValidKeyFormat(key2))

        assertEquals(AppAccessMode.ACTIVE, AppAccessMode.fromRaw("unknown"))
        assertEquals(AppAccessMode.MAINTENANCE, AppAccessMode.fromRaw("MAINTENANCE"))
        assertEquals(KeyApprovalStatus.PENDING, KeyApprovalStatus.fromRaw("unknown"))
        assertEquals("shakib_Ahmed_007", AppConfigDoc().resolvedTelegram())
    }
}
