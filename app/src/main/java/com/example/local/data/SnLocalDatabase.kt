package com.example.local.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface LocalActivityLogDao {
    @Query("SELECT * FROM local_activity_logs ORDER BY timestampMs DESC LIMIT 120")
    fun observeRecentLogs(): Flow<List<LocalActivityLogEntity>>

    @Insert
    suspend fun insert(log: LocalActivityLogEntity)

    @Query("DELETE FROM local_activity_logs")
    suspend fun clearAll()
}

@Dao
interface SavedSafFolderDao {
    @Query("SELECT * FROM saved_saf_folders ORDER BY addedAtMs DESC")
    fun observeFolders(): Flow<List<SavedSafFolderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(folder: SavedSafFolderEntity)

    @Query("DELETE FROM saved_saf_folders WHERE uriString = :uriString")
    suspend fun delete(uriString: String)
}

@Dao
interface PinnedLocalAppDao {
    @Query("SELECT * FROM pinned_local_apps ORDER BY label ASC")
    fun observePinnedApps(): Flow<List<PinnedLocalAppEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun pin(app: PinnedLocalAppEntity)

    @Query("DELETE FROM pinned_local_apps WHERE packageName = :packageName")
    suspend fun unpin(packageName: String)
}

@Dao
interface LocalDeviceProfileDao {
    @Query("SELECT * FROM local_device_profiles ORDER BY isDefault DESC, createdAtMs ASC")
    fun observeProfiles(): Flow<List<LocalDeviceProfileEntity>>

    @Query("SELECT COUNT(*) FROM local_device_profiles")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(profile: LocalDeviceProfileEntity): Long

    @Update
    suspend fun update(profile: LocalDeviceProfileEntity)

    @Query("DELETE FROM local_device_profiles WHERE id = :profileId")
    suspend fun deleteById(profileId: Long)
}

@Dao
interface ProfileShortcutDao {
    @Query("SELECT * FROM profile_shortcuts WHERE profileId = :profileId ORDER BY pageIndex ASC, addedAtMs ASC")
    fun observeShortcutsForProfile(profileId: Long): Flow<List<ProfileShortcutEntity>>

    @Query("SELECT * FROM profile_shortcuts ORDER BY addedAtMs ASC")
    fun observeAllShortcuts(): Flow<List<ProfileShortcutEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(shortcut: ProfileShortcutEntity): Long

    @Query("UPDATE profile_shortcuts SET folderName = :folderName, pageIndex = :pageIndex WHERE id = :id")
    suspend fun moveShortcut(id: Long, folderName: String?, pageIndex: Int)

    @Query("DELETE FROM profile_shortcuts WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM profile_shortcuts WHERE profileId = :profileId")
    suspend fun deleteForProfile(profileId: Long)
}

@Database(
    entities = [
        LocalActivityLogEntity::class,
        SavedSafFolderEntity::class,
        PinnedLocalAppEntity::class,
        LocalDeviceProfileEntity::class,
        ProfileShortcutEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class SnLocalDatabase : RoomDatabase() {
    abstract fun activityLogDao(): LocalActivityLogDao
    abstract fun savedFolderDao(): SavedSafFolderDao
    abstract fun pinnedAppDao(): PinnedLocalAppDao
    abstract fun profileDao(): LocalDeviceProfileDao
    abstract fun shortcutDao(): ProfileShortcutDao

    companion object {
        @Volatile
        private var instance: SnLocalDatabase? = null

        fun getInstance(context: Context): SnLocalDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    SnLocalDatabase::class.java,
                    "sn_cloud_phone_local.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
