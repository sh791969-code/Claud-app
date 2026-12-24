package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.CloudOtpMessageEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CloudOtpDao {
    @Query("SELECT * FROM cloud_otp_messages WHERE phoneId = :phoneId ORDER BY createdAt DESC, id DESC")
    fun observeForPhone(phoneId: Long): Flow<List<CloudOtpMessageEntity>>

    @Query("SELECT * FROM cloud_otp_messages WHERE phoneId = :phoneId ORDER BY createdAt DESC, id DESC")
    suspend fun getForPhoneOnce(phoneId: Long): List<CloudOtpMessageEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(message: CloudOtpMessageEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(messages: List<CloudOtpMessageEntity>)

    @Query("UPDATE cloud_otp_messages SET isVerified = 1 WHERE phoneId = :phoneId AND otpCode = :otpCode")
    suspend fun markOtpVerified(phoneId: Long, otpCode: String): Int

    @Query("DELETE FROM cloud_otp_messages WHERE id = :messageId")
    suspend fun deleteById(messageId: Long)

    @Query("DELETE FROM cloud_otp_messages WHERE phoneId = :phoneId")
    suspend fun deleteAllForPhone(phoneId: Long)
}
