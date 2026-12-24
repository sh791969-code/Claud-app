package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.CloudNoteEntity
import com.example.data.model.CloudOtpMessageEntity
import com.example.data.model.CloudPhoneEntity
import com.example.data.model.CustomCloudAppEntity
import com.example.data.model.InstalledVirtualAppEntity

@Database(
    entities = [
        CloudPhoneEntity::class,
        CloudNoteEntity::class,
        CustomCloudAppEntity::class,
        InstalledVirtualAppEntity::class,
        CloudOtpMessageEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class CloudPhoneDatabase : RoomDatabase() {
    abstract fun cloudPhoneDao(): CloudPhoneDao
    abstract fun cloudNoteDao(): CloudNoteDao
    abstract fun customCloudAppDao(): CustomCloudAppDao
    abstract fun installedVirtualAppDao(): InstalledVirtualAppDao
    abstract fun cloudOtpDao(): CloudOtpDao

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

        fun getInstance(context: Context): CloudPhoneDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    CloudPhoneDatabase::class.java,
                    "cloud_phone_db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
