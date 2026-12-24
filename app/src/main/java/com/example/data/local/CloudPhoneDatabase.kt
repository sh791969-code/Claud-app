package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.CloudNoteEntity
import com.example.data.model.CloudPhoneEntity
import com.example.data.model.CustomCloudAppEntity
import com.example.data.model.InstalledVirtualAppEntity

@Database(
    entities = [
        CloudPhoneEntity::class,
        CloudNoteEntity::class,
        CustomCloudAppEntity::class,
        InstalledVirtualAppEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class CloudPhoneDatabase : RoomDatabase() {
    abstract fun cloudPhoneDao(): CloudPhoneDao
    abstract fun cloudNoteDao(): CloudNoteDao
    abstract fun customCloudAppDao(): CustomCloudAppDao
    abstract fun installedVirtualAppDao(): InstalledVirtualAppDao

    companion object {
        @Volatile
        private var INSTANCE: CloudPhoneDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `installed_virtual_apps` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `phoneId` INTEGER NOT NULL,
                        `appKey` TEXT NOT NULL,
                        `name` TEXT NOT NULL,
                        `url` TEXT NOT NULL,
                        `category` TEXT NOT NULL,
                        `badgeColorHex` INTEGER NOT NULL,
                        `installedAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `cloud_phones` ADD COLUMN `clonedFromPhoneId` INTEGER")
                db.execSQL("ALTER TABLE `cloud_phones` ADD COLUMN `syncGroupId` TEXT")
                db.execSQL("ALTER TABLE `cloud_phones` ADD COLUMN `isMirrorSyncEnabled` INTEGER NOT NULL DEFAULT 1")
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `cloud_phones` ADD COLUMN `countryCode` TEXT NOT NULL DEFAULT 'BD'")
                db.execSQL("ALTER TABLE `cloud_phones` ADD COLUMN `countryName` TEXT NOT NULL DEFAULT 'Bangladesh'")
                db.execSQL("ALTER TABLE `cloud_phones` ADD COLUMN `countryFlag` TEXT NOT NULL DEFAULT '🇧🇩'")
                db.execSQL("ALTER TABLE `cloud_phones` ADD COLUMN `dialCode` TEXT NOT NULL DEFAULT '+880'")
                db.execSQL("ALTER TABLE `cloud_phones` ADD COLUMN `numberRange` TEXT NOT NULL DEFAULT '17xx'")
                db.execSQL("ALTER TABLE `cloud_phones` ADD COLUMN `phoneNumber` TEXT NOT NULL DEFAULT '+880 1742-839104'")
                db.execSQL("ALTER TABLE `cloud_phones` ADD COLUMN `accountName` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `cloud_phones` ADD COLUMN `accountVerified` INTEGER NOT NULL DEFAULT 0")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `cloud_otp_messages` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `phoneId` INTEGER NOT NULL,
                        `sender` TEXT NOT NULL,
                        `serviceName` TEXT NOT NULL,
                        `otpCode` TEXT NOT NULL,
                        `messageBody` TEXT NOT NULL,
                        `countryFlag` TEXT NOT NULL,
                        `countryName` TEXT NOT NULL,
                        `recipientNumber` TEXT NOT NULL,
                        `isVerified` INTEGER NOT NULL DEFAULT 0,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("DROP TABLE IF EXISTS `cloud_otp_messages`")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `cloud_phones_new` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `name` TEXT NOT NULL,
                        `brand` TEXT NOT NULL,
                        `modelId` TEXT NOT NULL,
                        `modelName` TEXT NOT NULL,
                        `osSkin` TEXT NOT NULL,
                        `androidVersion` TEXT NOT NULL,
                        `ramGb` INTEGER NOT NULL,
                        `storageGb` INTEGER NOT NULL,
                        `performanceMode` TEXT NOT NULL,
                        `isRunning` INTEGER NOT NULL,
                        `isMiniDesktopOpen` INTEGER NOT NULL,
                        `miniX` REAL NOT NULL,
                        `miniY` REAL NOT NULL,
                        `activeAppId` TEXT NOT NULL,
                        `browserUrl` TEXT NOT NULL,
                        `wallpaperKey` TEXT NOT NULL,
                        `customWallpaperUri` TEXT,
                        `clonedFromPhoneId` INTEGER,
                        `syncGroupId` TEXT,
                        `isMirrorSyncEnabled` INTEGER NOT NULL,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT INTO `cloud_phones_new` (
                        `id`, `name`, `brand`, `modelId`, `modelName`, `osSkin`, `androidVersion`,
                        `ramGb`, `storageGb`, `performanceMode`, `isRunning`, `isMiniDesktopOpen`,
                        `miniX`, `miniY`, `activeAppId`, `browserUrl`, `wallpaperKey`,
                        `customWallpaperUri`, `clonedFromPhoneId`, `syncGroupId`,
                        `isMirrorSyncEnabled`, `createdAt`
                    )
                    SELECT
                        `id`, `name`, `brand`, `modelId`, `modelName`, `osSkin`, `androidVersion`,
                        `ramGb`, `storageGb`, `performanceMode`, `isRunning`, `isMiniDesktopOpen`,
                        `miniX`, `miniY`, CASE WHEN `activeAppId` = 'messages' THEN 'home' ELSE `activeAppId` END,
                        `browserUrl`, `wallpaperKey`, `customWallpaperUri`, `clonedFromPhoneId`,
                        `syncGroupId`, `isMirrorSyncEnabled`, `createdAt`
                    FROM `cloud_phones`
                    """.trimIndent()
                )
                db.execSQL("DROP TABLE `cloud_phones`")
                db.execSQL("ALTER TABLE `cloud_phones_new` RENAME TO `cloud_phones`")
            }
        }

        fun getInstance(context: Context): CloudPhoneDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    CloudPhoneDatabase::class.java,
                    "cloud_phone_db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
