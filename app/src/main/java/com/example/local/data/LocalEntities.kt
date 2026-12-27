package com.example.local.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "local_activity_logs")
data class LocalActivityLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val timestampMs: Long,
    val category: String,
    val title: String,
    val detail: String,
    val status: String
)

@Entity(tableName = "saved_saf_folders")
data class SavedSafFolderEntity(
    @PrimaryKey val uriString: String,
    val displayName: String,
    val addedAtMs: Long
)

@Entity(tableName = "pinned_local_apps")
data class PinnedLocalAppEntity(
    @PrimaryKey val packageName: String,
    val label: String,
    val addedAtMs: Long
)

/**
 * Isolated local Cloud Phone profile stored offline in Room.
 * Each profile owns its own settings, wallpaper, layout, app shortcut list,
 * and separate app-scoped storage folder (`filesDir/profiles/<storageFolderName>`).
 * NOTE: Profiles do NOT run separate Android OS kernels unless real hardware virtualization exists.
 */
@Entity(tableName = "local_device_profiles")
data class LocalDeviceProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val wallpaperKey: String = "cobalt_glass",
    val gridColumns: Int = 4,
    val showClockWidget: Boolean = true,
    val showSystemWidget: Boolean = true,
    val showDock: Boolean = true,
    val storageFolderName: String = "",
    val isDefault: Boolean = false,
    // Internal per-profile Cloud Phone Settings (never alter or open host Android Settings)
    val accentKey: String = "cobalt",
    val brightnessPercent: Int = 100,
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val batterySaverMode: Boolean = false,
    val profileWifiTag: Boolean = true,
    val profileBluetoothTag: Boolean = false,
    val profileAirplaneTag: Boolean = false,
    val profileNotes: String = "",
    val createdAtMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "profile_shortcuts")
data class ProfileShortcutEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val profileId: Long,
    val packageName: String,
    val label: String,
    val pageIndex: Int = 0,
    val folderName: String? = null,
    val isInternal: Boolean = false,
    val addedAtMs: Long = System.currentTimeMillis()
)
