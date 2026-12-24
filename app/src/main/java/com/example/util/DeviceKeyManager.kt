package com.example.util

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import com.example.data.model.SecurityConstants
import java.security.SecureRandom

object DeviceKeyManager {
    private const val PREFS_NAME = "cloudphone_security_prefs"
    private const val KEY_DEVICE_ACCESS = "install_unique_device_key"
    private val ALPHABET = "23456789ABCDEFGHJKLMNPQRSTUVWXYZ"
    private val secureRandom = SecureRandom()

    @SuppressLint("HardwareIds")
    fun getOrCreateDeviceKey(context: Context): String {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val existing = prefs.getString(KEY_DEVICE_ACCESS, null)
        if (!existing.isNullOrBlank() && isValidKeyFormat(existing)) {
            return existing
        }

        val androidId = runCatching {
            Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
        }.getOrNull().orEmpty()

        val generated = generateUniqueKey(seedHint = "$androidId:${System.nanoTime()}:${Build.MODEL}")
        prefs.edit().putString(KEY_DEVICE_ACCESS, generated).apply()
        return generated
    }

    fun generateUniqueKey(seedHint: String = ""): String {
        val mixedSeed = seedHint.hashCode().toLong() xor secureRandom.nextLong()
        val seededRandom = SecureRandom().apply {
            setSeed(mixedSeed)
        }
        fun block(length: Int): String = buildString(length) {
            repeat(length) {
                val idx = (secureRandom.nextInt(ALPHABET.length) + seededRandom.nextInt(ALPHABET.length)) % ALPHABET.length
                append(ALPHABET[idx])
            }
        }
        return "SKB-${block(4)}-${block(4)}-${block(4)}"
    }

    fun isValidKeyFormat(key: String): Boolean {
        return key.length in 6..64 && key.matches(Regex("^[a-zA-Z0-9_\\-]+$"))
    }

    fun getDeviceModelLabel(): String {
        val brand = Build.MANUFACTURER.orEmpty().trim().replaceFirstChar { it.uppercase() }
        val model = Build.MODEL.orEmpty().trim()
        val combined = listOf(brand, model).filter { it.isNotBlank() }.distinct().joinToString(" ")
        return combined.ifBlank { "Android Device" }.take(120)
    }

    fun buildApprovalRequestMessage(
        deviceKey: String,
        userName: String,
        userEmail: String,
        deviceModel: String
    ): String {
        return buildString {
            appendLine("Assalamu Alaikum Leader, please approve my CloudPhone Key:")
            appendLine("Key: $deviceKey")
            if (userName.isNotBlank()) appendLine("Name: $userName")
            if (userEmail.isNotBlank()) appendLine("Email: $userEmail")
            if (deviceModel.isNotBlank()) appendLine("Device: $deviceModel")
        }.trim()
    }

    fun openTelegramInbox(
        context: Context,
        telegramUsername: String,
        prefilledMessage: String? = null
    ) {
        val cleanHandle = telegramUsername.trim()
            .removePrefix("@")
            .ifBlank { SecurityConstants.DEFAULT_TELEGRAM_USERNAME }
        val encodedText = prefilledMessage?.let { Uri.encode(it) }

        val tgDeepLink = if (!encodedText.isNullOrBlank()) {
            "tg://resolve?domain=$cleanHandle&text=$encodedText"
        } else {
            "tg://resolve?domain=$cleanHandle"
        }
        val webFallback = if (!encodedText.isNullOrBlank()) {
            "https://t.me/$cleanHandle?text=$encodedText"
        } else {
            "https://t.me/$cleanHandle"
        }

        val tgIntent = Intent(Intent.ACTION_VIEW, Uri.parse(tgDeepLink)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val launchedTg = runCatching {
            context.startActivity(tgIntent)
            true
        }.getOrDefault(false)

        if (!launchedTg) {
            val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse(webFallback)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching { context.startActivity(webIntent) }
        }
    }
}
