package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.AppAccessMode
import com.example.data.model.AppConfigDoc
import com.example.data.model.DeviceKeyDoc
import com.example.data.model.KeyApprovalStatus
import com.example.data.model.SecurityConstants
import com.example.data.repository.SecurityControlRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface SecurityUiState<out T> {
    data object Loading : SecurityUiState<Nothing>
    data class Success<T>(val data: T) : SecurityUiState<T>
    data class Error(val message: String) : SecurityUiState<Nothing>
}

class SecurityControlViewModel(
    private val repository: SecurityControlRepository,
    val currentUserId: String,
    val userEmail: String,
    val userEmailVerified: Boolean,
    val userName: String,
    val deviceKey: String,
    val deviceModel: String
) : ViewModel() {

    private val isPrimaryAdmin: Boolean =
        userEmail.equals(SecurityConstants.PRIMARY_ADMIN_EMAIL, ignoreCase = true) && userEmailVerified

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val events: SharedFlow<String> = _events.asSharedFlow()

    val isDelegatedAdmin: StateFlow<Boolean> = repository.observeIsDelegatedAdmin(currentUserId)
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            emit(false)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = false
        )

    val isAdmin: StateFlow<Boolean> = isDelegatedAdmin
        .map { delegated -> isPrimaryAdmin || delegated }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = isPrimaryAdmin
        )

    val appConfigState: StateFlow<SecurityUiState<AppConfigDoc>> = repository.observeAppConfig()
        .map<AppConfigDoc, SecurityUiState<AppConfigDoc>> { SecurityUiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing app_config", rootError)
            emit(SecurityUiState.Error(rootError.message ?: "Failed to check app status"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = SecurityUiState.Loading
        )

    val myDeviceKeyState: StateFlow<SecurityUiState<DeviceKeyDoc?>> =
        repository.observeMyDeviceKey(currentUserId, deviceKey)
            .map<DeviceKeyDoc?, SecurityUiState<DeviceKeyDoc?>> { SecurityUiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing my device key", rootError)
                emit(SecurityUiState.Error(rootError.message ?: "Failed to verify device key"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = SecurityUiState.Loading
            )

    @Suppress("OPT_IN_USAGE")
    val allDeviceKeysState: StateFlow<SecurityUiState<List<DeviceKeyDoc>>> = isAdmin
        .flatMapLatest { admin ->
            if (!admin) {
                flowOf<SecurityUiState<List<DeviceKeyDoc>>>(SecurityUiState.Success(emptyList()))
            } else {
                repository.observeAllDeviceKeys()
                    .map<List<DeviceKeyDoc>, SecurityUiState<List<DeviceKeyDoc>>> { SecurityUiState.Success(it) }
                    .catch { error ->
                        val firestoreError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (firestoreError == null && error is CancellationException) throw error
                        val rootError = firestoreError ?: error
                        Log.w(TAG, "Error observing all device keys", rootError)
                        emit(SecurityUiState.Error(rootError.message ?: "Failed to load device keys"))
                    }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = SecurityUiState.Loading
        )

    val isFullAppUnlocked: StateFlow<Boolean> = combine(
        isAdmin,
        appConfigState,
        myDeviceKeyState
    ) { admin, configUi, keyUi ->
        if (admin) {
            true
        } else {
            val mode = (configUi as? SecurityUiState.Success)?.data?.resolvedMode()
            val keyStatus = (keyUi as? SecurityUiState.Success)?.data?.resolvedStatus()
            mode == AppAccessMode.ACTIVE && keyStatus == KeyApprovalStatus.APPROVED
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = isPrimaryAdmin
    )

    init {
        viewModelScope.launch {
            if (isPrimaryAdmin) {
                repository.ensureDefaultAppConfigForAdmin()
            } else {
                repository.ensureMyDeviceKeyRegistered(
                    keyCode = deviceKey,
                    userId = currentUserId,
                    userEmail = userEmail,
                    userName = userName,
                    deviceModel = deviceModel
                ).onFailure { err ->
                    _events.tryEmit("Key registration error: ${err.localizedMessage ?: "Check connection"}")
                }
            }
        }
    }

    fun refreshMyKeyRegistration() {
        viewModelScope.launch {
            repository.ensureMyDeviceKeyRegistered(
                keyCode = deviceKey,
                userId = currentUserId,
                userEmail = userEmail,
                userName = userName,
                deviceModel = deviceModel
            ).onSuccess {
                _events.tryEmit("Device key status synced with server.")
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Failed to refresh status")
            }
        }
    }

    fun updateAppConfig(
        mode: AppAccessMode,
        statusMessage: String,
        telegramUsername: String,
        minVersion: String = "1.0"
    ) {
        viewModelScope.launch {
            repository.updateAppConfig(
                mode = mode,
                statusMessage = statusMessage,
                telegramUsername = telegramUsername,
                minVersion = minVersion
            ).onSuccess {
                _events.tryEmit("App mode updated to ${mode.label}")
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Failed to update app mode")
            }
        }
    }

    fun approveKey(keyCode: String) {
        viewModelScope.launch {
            val actor = userEmail.ifBlank { currentUserId }
            repository.setDeviceKeyStatus(keyCode, KeyApprovalStatus.APPROVED, actor)
                .onSuccess { _events.tryEmit("Approved $keyCode") }
                .onFailure { err -> _events.tryEmit(err.localizedMessage ?: "Approve failed") }
        }
    }

    fun revokeKey(keyCode: String) {
        viewModelScope.launch {
            val actor = userEmail.ifBlank { currentUserId }
            repository.setDeviceKeyStatus(keyCode, KeyApprovalStatus.REVOKED, actor)
                .onSuccess { _events.tryEmit("Blocked $keyCode") }
                .onFailure { err -> _events.tryEmit(err.localizedMessage ?: "Block failed") }
        }
    }

    fun deleteKey(keyCode: String) {
        viewModelScope.launch {
            repository.deleteDeviceKey(keyCode)
                .onSuccess { _events.tryEmit("Deleted $keyCode") }
                .onFailure { err -> _events.tryEmit(err.localizedMessage ?: "Delete failed") }
        }
    }

    private companion object {
        const val TAG = "SecurityControlVM"
    }
}
