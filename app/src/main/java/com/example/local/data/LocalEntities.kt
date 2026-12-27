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
 * Local customizable phone/launcher profile stored offline in Room.
 * NOTE: Profiles customize launcher layout and isolate SN app-scoped storage;
 * they do NOT run separate Android OS kernels unless hardware virtualization is available.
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
    val addedAtMs: Long = System.currentTimeMillis()
)
