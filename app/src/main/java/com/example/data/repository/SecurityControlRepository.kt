package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.model.AppAccessMode
import com.example.data.model.AppConfigDoc
import com.example.data.model.DeviceKeyDoc
import com.example.data.model.KeyApprovalStatus
import com.example.data.model.SecurityConstants
import com.example.data.remote.OperationType
import com.example.data.remote.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class SecurityControlRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        db = FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    fun observeAppConfig(): Flow<AppConfigDoc> {
        return db.collection(SecurityConstants.APP_CONFIG_COLLECTION)
            .document(SecurityConstants.APP_CONFIG_GLOBAL_DOC)
            .snapshots()
            .map { snapshot ->
                if (!snapshot.exists()) {
                    AppConfigDoc()
                } else {
                    snapshot.toObject(
                        AppConfigDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ) ?: AppConfigDoc()
                }
            }
    }

    fun observeMyDeviceKey(userId: String, keyCode: String): Flow<DeviceKeyDoc?> {
        return db.collection(SecurityConstants.DEVICE_KEYS_COLLECTION)
            .whereEqualTo("userId", userId)
            .whereEqualTo("keyCode", keyCode)
            .snapshots()
            .map { snapshot ->
                snapshot.documents.firstOrNull()?.toObject(
                    DeviceKeyDoc::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
    }

    fun observeAllDeviceKeys(): Flow<List<DeviceKeyDoc>> {
        return db.collection(SecurityConstants.DEVICE_KEYS_COLLECTION)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    DeviceKeyDoc::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedWith(
                    compareBy<DeviceKeyDoc> {
                        when (it.resolvedStatus()) {
                            KeyApprovalStatus.PENDING -> 0
                            KeyApprovalStatus.APPROVED -> 1
                            KeyApprovalStatus.REVOKED -> 2
                        }
                    }.thenByDescending { it.updatedAt?.seconds ?: 0L }
                )
            }
    }

    fun observeIsDelegatedAdmin(userId: String): Flow<Boolean> {
        return db.collection(SecurityConstants.ADMINS_COLLECTION)
            .document(userId)
            .snapshots()
            .map { it.exists() }
    }

    suspend fun ensureMyDeviceKeyRegistered(
        keyCode: String,
        userId: String,
        userEmail: String,
        userName: String,
        deviceModel: String
    ): Result<Unit> {
        val path = "${SecurityConstants.DEVICE_KEYS_COLLECTION}/$keyCode"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch; refusing cross-user write." }
            require(keyCode.length in 6..64) { "Invalid device key format." }

            val safeName = userName.trim().ifBlank { "Cloud User" }.take(100)
            val safeEmail = userEmail.trim().take(200)
            val safeModel = deviceModel.trim().ifBlank { "Android Device" }.take(120)

            val existingSnap = db.collection(SecurityConstants.DEVICE_KEYS_COLLECTION)
                .whereEqualTo("userId", uid)
                .whereEqualTo("keyCode", keyCode)
                .limit(1)
                .get()
                .await()

            val docRef = db.collection(SecurityConstants.DEVICE_KEYS_COLLECTION).document(keyCode)
            if (existingSnap.isEmpty) {
                val payload = mapOf(
                    "keyCode" to keyCode,
                    "userId" to uid,
                    "userEmail" to safeEmail,
                    "userName" to safeName,
                    "deviceModel" to safeModel,
                    "status" to KeyApprovalStatus.PENDING.name,
                    "approvedBy" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else {
                docRef.update(
                    mapOf(
                        "userName" to safeName,
                        "deviceModel" to safeModel,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun ensureDefaultAppConfigForAdmin(): Result<Unit> {
        val path = "${SecurityConstants.APP_CONFIG_COLLECTION}/${SecurityConstants.APP_CONFIG_GLOBAL_DOC}"
        return try {
            val uid = requireUserId()
            val docRef = db.collection(SecurityConstants.APP_CONFIG_COLLECTION)
                .document(SecurityConstants.APP_CONFIG_GLOBAL_DOC)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val payload = mapOf(
                    "mode" to AppAccessMode.ACTIVE.name,
                    "statusMessage" to "অ্যাপ আপডেটের কাজ চলছে। অনুগ্রহ করে কিছুক্ষণ পর আবার চেষ্টা করুন।",
                    "telegramUsername" to SecurityConstants.DEFAULT_TELEGRAM_USERNAME,
                    "minVersion" to "1.0",
                    "updatedByUid" to uid,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateAppConfig(
        mode: AppAccessMode,
        statusMessage: String,
        telegramUsername: String,
        minVersion: String = "1.0"
    ): Result<Unit> {
        val path = "${SecurityConstants.APP_CONFIG_COLLECTION}/${SecurityConstants.APP_CONFIG_GLOBAL_DOC}"
        return try {
            val uid = requireUserId()
            val cleanMsg = statusMessage.trim().take(300)
            val cleanTg = telegramUsername.trim().removePrefix("@")
                .ifBlank { SecurityConstants.DEFAULT_TELEGRAM_USERNAME }
                .take(64)
            val cleanVer = minVersion.trim().ifBlank { "1.0" }.take(32)

            val docRef = db.collection(SecurityConstants.APP_CONFIG_COLLECTION)
                .document(SecurityConstants.APP_CONFIG_GLOBAL_DOC)
            val payload = mapOf(
                "mode" to mode.name,
                "statusMessage" to cleanMsg,
                "telegramUsername" to cleanTg,
                "minVersion" to cleanVer,
                "updatedByUid" to uid,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun setDeviceKeyStatus(
        keyCode: String,
        newStatus: KeyApprovalStatus,
        adminEmailOrUid: String
    ): Result<Unit> {
        val path = "${SecurityConstants.DEVICE_KEYS_COLLECTION}/$keyCode"
        return try {
            requireUserId()
            require(keyCode.isNotBlank()) { "Key code must not be blank." }
            val docRef = db.collection(SecurityConstants.DEVICE_KEYS_COLLECTION).document(keyCode)
            docRef.update(
                mapOf(
                    "status" to newStatus.name,
                    "approvedBy" to adminEmailOrUid.take(200),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteDeviceKey(keyCode: String): Result<Unit> {
        val path = "${SecurityConstants.DEVICE_KEYS_COLLECTION}/$keyCode"
        return try {
            requireUserId()
            require(keyCode.isNotBlank()) { "Key code must not be blank." }
            db.collection(SecurityConstants.DEVICE_KEYS_COLLECTION)
                .document(keyCode)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
