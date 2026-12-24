package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cloud_otp_messages")
data class CloudOtpMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val phoneId: Long,
    val sender: String,
    val serviceName: String,
    val otpCode: String,
    val messageBody: String,
    val countryFlag: String,
    val countryName: String,
    val recipientNumber: String,
    val isVerified: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
