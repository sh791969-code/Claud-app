package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

object SecurityConstants {
    const val PRIMARY_ADMIN_EMAIL = "sh791969@gmail.com"
    const val DEFAULT_TELEGRAM_USERNAME = "shakib_Ahmed_007"
    const val APP_CONFIG_COLLECTION = "app_config"
    const val APP_CONFIG_GLOBAL_DOC = "global"
    const val DEVICE_KEYS_COLLECTION = "device_keys"
    const val ADMINS_COLLECTION = "admins"
}

enum class AppAccessMode(
    val label: String,
    val bengaliTitle: String
) {
    ACTIVE("App ON", "অ্যাপ চালু আছে"),
    OFF("App OFF", "অ্যাপ বন্ধ আছে"),
    MAINTENANCE("App Update", "অ্যাপ আপডেট চলছে");

    companion object {
        fun fromRaw(raw: String?): AppAccessMode =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: ACTIVE
    }
}

enum class KeyApprovalStatus(val label: String) {
    PENDING("Pending Approval"),
    APPROVED("Approved"),
    REVOKED("Blocked");

    companion object {
        fun fromRaw(raw: String?): KeyApprovalStatus =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: PENDING
    }
}

@Keep
@IgnoreExtraProperties
data class AppConfigDoc(
    val mode: String = AppAccessMode.ACTIVE.name,
    val statusMessage: String = "অ্যাপ আপডেটের কাজ চলছে। অনুগ্রহ করে কিছুক্ষণ পর আবার চেষ্টা করুন।",
    val telegramUsername: String = SecurityConstants.DEFAULT_TELEGRAM_USERNAME,
    val minVersion: String = "1.0",
    val updatedByUid: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun resolvedMode(): AppAccessMode = AppAccessMode.fromRaw(mode)
    fun resolvedTelegram(): String =
        telegramUsername.trim().removePrefix("@").ifBlank { SecurityConstants.DEFAULT_TELEGRAM_USERNAME }
}

@Keep
@IgnoreExtraProperties
data class DeviceKeyDoc(
    @DocumentId val id: String = "",
    val keyCode: String = "",
    val userId: String = "",
    val userEmail: String = "",
    val userName: String = "",
    val deviceModel: String = "",
    val status: String = KeyApprovalStatus.PENDING.name,
    val approvedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun resolvedStatus(): KeyApprovalStatus = KeyApprovalStatus.fromRaw(status)
    fun effectiveKey(): String = keyCode.ifBlank { id }
}

@Keep
@IgnoreExtraProperties
data class AdminEntryDoc(
    val uid: String = "",
    val email: String = "",
    val role: String = "ADMIN",
    @ServerTimestamp val createdAt: Timestamp? = null
)
