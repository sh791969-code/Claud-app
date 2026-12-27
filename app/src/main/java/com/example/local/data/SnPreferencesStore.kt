package com.example.local.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.snLocalDataStore by preferencesDataStore(name = "sn_cloud_phone_settings")

data class SnLocalPreferences(
    val customDeviceLabel: String = "",
    val compactDashboard: Boolean = false,
    val blueGlowEnabled: Boolean = true,
    val autoRefreshMetrics: Boolean = true,
    val showSystemApps: Boolean = false,
    val lastRootCheckSummary: String = "Not checked yet"
)

class SnPreferencesStore(private val context: Context) {
    private object Keys {
        val CUSTOM_DEVICE_LABEL = stringPreferencesKey("custom_device_label")
        val COMPACT_DASHBOARD = booleanPreferencesKey("compact_dashboard")
        val BLUE_GLOW_ENABLED = booleanPreferencesKey("blue_glow_enabled")
        val AUTO_REFRESH_METRICS = booleanPreferencesKey("auto_refresh_metrics")
        val SHOW_SYSTEM_APPS = booleanPreferencesKey("show_system_apps")
        val LAST_ROOT_SUMMARY = stringPreferencesKey("last_root_summary")
    }

    val preferencesFlow: Flow<SnLocalPreferences> = context.snLocalDataStore.data.map { prefs ->
        SnLocalPreferences(
            customDeviceLabel = prefs[Keys.CUSTOM_DEVICE_LABEL].orEmpty(),
            compactDashboard = prefs[Keys.COMPACT_DASHBOARD] ?: false,
            blueGlowEnabled = prefs[Keys.BLUE_GLOW_ENABLED] ?: true,
            autoRefreshMetrics = prefs[Keys.AUTO_REFRESH_METRICS] ?: true,
            showSystemApps = prefs[Keys.SHOW_SYSTEM_APPS] ?: false,
            lastRootCheckSummary = prefs[Keys.LAST_ROOT_SUMMARY] ?: "Not checked yet"
        )
    }

    suspend fun setCustomDeviceLabel(label: String) {
        context.snLocalDataStore.edit { it[Keys.CUSTOM_DEVICE_LABEL] = label.trim().take(48) }
    }

    suspend fun setCompactDashboard(enabled: Boolean) {
        context.snLocalDataStore.edit { it[Keys.COMPACT_DASHBOARD] = enabled }
    }

    suspend fun setBlueGlowEnabled(enabled: Boolean) {
        context.snLocalDataStore.edit { it[Keys.BLUE_GLOW_ENABLED] = enabled }
    }

    suspend fun setAutoRefreshMetrics(enabled: Boolean) {
        context.snLocalDataStore.edit { it[Keys.AUTO_REFRESH_METRICS] = enabled }
    }

    suspend fun setShowSystemApps(enabled: Boolean) {
        context.snLocalDataStore.edit { it[Keys.SHOW_SYSTEM_APPS] = enabled }
    }

    suspend fun setLastRootSummary(summary: String) {
        context.snLocalDataStore.edit { it[Keys.LAST_ROOT_SUMMARY] = summary.take(180) }
    }
}
