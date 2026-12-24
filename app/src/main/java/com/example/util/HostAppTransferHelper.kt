package com.example.util

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.data.model.InstalledVirtualAppEntity
import com.example.data.model.PlayStoreCatalogItem

object HostAppTransferHelper {
    const val HOST_KEY_PREFIX = "host:"
    const val SANDBOX_URL_PREFIX = "sandbox://host/"

    private val knownWebUrls: Map<String, String> = mapOf(
        "com.facebook.katana" to "https://m.facebook.com",
        "com.facebook.lite" to "https://m.facebook.com",
        "com.facebook.orca" to "https://www.messenger.com",
        "com.instagram.android" to "https://www.instagram.com",
        "com.instagram.lite" to "https://www.instagram.com",
        "com.zhiliaoapp.musically" to "https://www.tiktok.com",
        "com.ss.android.ugc.trill" to "https://www.tiktok.com",
        "com.google.android.youtube" to "https://m.youtube.com",
        "org.telegram.messenger" to "https://web.telegram.org",
        "org.telegram.plus" to "https://web.telegram.org",
        "com.whatsapp" to "https://web.whatsapp.com",
        "com.whatsapp.w4b" to "https://web.whatsapp.com",
        "com.twitter.android" to "https://x.com",
        "com.discord" to "https://discord.com/app",
        "com.reddit.frontpage" to "https://www.reddit.com",
        "com.spotify.music" to "https://open.spotify.com",
        "com.google.android.gm" to "https://mail.google.com",
        "com.google.android.apps.maps" to "https://maps.google.com",
        "com.google.android.apps.docs" to "https://docs.google.com",
        "com.google.android.apps.photos" to "https://photos.google.com",
        "com.google.android.googlequicksearchbox" to "https://www.google.com",
        "com.android.chrome" to "https://www.google.com",
        "com.netflix.mediaclient" to "https://www.netflix.com",
        "com.linkedin.android" to "https://www.linkedin.com",
        "com.pinterest" to "https://www.pinterest.com",
        "com.snapchat.android" to "https://web.snapchat.com",
        "com.daraz.android" to "https://www.daraz.com.bd",
        "com.alibaba.aliexpresshd" to "https://m.aliexpress.com",
        "com.amazon.mShop.android.shopping" to "https://www.amazon.com",
        "com.openai.chatgpt" to "https://chatgpt.com",
        "com.github.android" to "https://github.com",
        "org.wikipedia" to "https://en.m.wikipedia.org"
    )

    private val palette = listOf(
        0xFF00E5FFL,
        0xFF00E676L,
        0xFFFF9100L,
        0xFFFF4081L,
        0xFF7C4DFFL,
        0xFF29B6F6L,
        0xFFFFC400L,
        0xFF26A69AL
    )

    fun appKeyForHost(packageName: String): String = "$HOST_KEY_PREFIX$packageName"

    fun isTransferredHostApp(app: InstalledVirtualAppEntity): Boolean =
        app.appKey.startsWith(HOST_KEY_PREFIX)

    fun extractPackageName(appKey: String): String? =
        if (appKey.startsWith(HOST_KEY_PREFIX)) appKey.removePrefix(HOST_KEY_PREFIX) else null

    fun isSandboxUrl(url: String): Boolean = url.startsWith(SANDBOX_URL_PREFIX)

    fun resolveCloudUrl(packageName: String, label: String): String {
        knownWebUrls[packageName]?.let { return it }
        val lowerPkg = packageName.lowercase()
        val lowerName = label.lowercase()
        return when {
            "facebook" in lowerName || "facebook" in lowerPkg -> "https://m.facebook.com"
            "messenger" in lowerName -> "https://www.messenger.com"
            "instagram" in lowerName -> "https://www.instagram.com"
            "tiktok" in lowerName -> "https://www.tiktok.com"
            "youtube" in lowerName -> "https://m.youtube.com"
            "telegram" in lowerName -> "https://web.telegram.org"
            "whatsapp" in lowerName -> "https://web.whatsapp.com"
            "twitter" in lowerName || lowerName == "x" -> "https://x.com"
            "spotify" in lowerName -> "https://open.spotify.com"
            "discord" in lowerName -> "https://discord.com/app"
            "reddit" in lowerName -> "https://www.reddit.com"
            "gmail" in lowerName -> "https://mail.google.com"
            "maps" in lowerName -> "https://maps.google.com"
            "wikipedia" in lowerName -> "https://en.m.wikipedia.org"
            "netflix" in lowerName -> "https://www.netflix.com"
            "daraz" in lowerName -> "https://www.daraz.com.bd"
            "chrome" in lowerName || "browser" in lowerName -> "https://www.google.com"
            else -> "$SANDBOX_URL_PREFIX$packageName"
        }
    }

    fun toTransferItem(hostApp: InstalledHostApp): PlayStoreCatalogItem {
        val color = palette[kotlin.math.abs(hostApp.packageName.hashCode()) % palette.size]
        return PlayStoreCatalogItem(
            appKey = appKeyForHost(hostApp.packageName),
            name = hostApp.label,
            developer = hostApp.packageName,
            category = "Transferred",
            rating = "Cloud",
            sizeLabel = "Isolated",
            url = resolveCloudUrl(hostApp.packageName, hostApp.label),
            badgeColorHex = color
        )
    }

    fun extractIntentFallbackUrl(intentUrl: String): String? {
        if (!intentUrl.startsWith("intent://")) return null
        val marker = "S.browser_fallback_url="
        val start = intentUrl.indexOf(marker)
        if (start == -1) return null
        val valueStart = start + marker.length
        val end = intentUrl.indexOf(';', valueStart).let { if (it == -1) intentUrl.length else it }
        val decoded = runCatching {
            Uri.decode(intentUrl.substring(valueStart, end))
        }.getOrNull() ?: return null
        return decoded.takeIf { it.startsWith("http://") || it.startsWith("https://") }
    }

    fun drawableToImageBitmap(drawable: Drawable?, sizePx: Int = 128): ImageBitmap? {
        if (drawable == null) return null
        return runCatching {
            if (drawable is BitmapDrawable && drawable.bitmap != null) {
                drawable.bitmap.asImageBitmap()
            } else {
                val width = drawable.intrinsicWidth.takeIf { it > 0 } ?: sizePx
                val height = drawable.intrinsicHeight.takeIf { it > 0 } ?: sizePx
                val targetW = width.coerceIn(48, 192)
                val targetH = height.coerceIn(48, 192)
                val bitmap = Bitmap.createBitmap(targetW, targetH, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(bitmap)
                drawable.setBounds(0, 0, canvas.width, canvas.height)
                drawable.draw(canvas)
                bitmap.asImageBitmap()
            }
        }.getOrNull()
    }
}
