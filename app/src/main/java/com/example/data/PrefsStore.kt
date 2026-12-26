package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.teflPrefs: DataStore<Preferences> by preferencesDataStore(name = "teflpath_prefs")

data class AutomationPrefs(
    val aiJobManagerEnabled: Boolean = true,
    val autoReviewEnabled: Boolean = true,
    val alertsEnabled: Boolean = true,
    val autoFetchHours: Long = 6L,
    val lastFetchEpochMs: Long = 0L,
    val lastReviewCount: Int = 0,
    val lastOfflineSyncEpochMs: Long = 0L,
    val offlineItemCount: Int = 0,
    val bundledCvSeeded: Boolean = false,
    val connectedTeflSites: Set<String> = emptySet(),
    val online24x7FastMode: Boolean = true
)

class PrefsStore(private val context: Context) {
    private val keyAiManager = booleanPreferencesKey("ai_job_manager_enabled")
    private val keyAutoReview = booleanPreferencesKey("auto_review_enabled")
    private val keyAlerts = booleanPreferencesKey("alerts_enabled")
    private val keyInterval = longPreferencesKey("auto_fetch_hours")
    private val keyLastFetch = longPreferencesKey("last_fetch_epoch_ms")
    private val keyLastReviewCount = longPreferencesKey("last_review_count")
    private val keyLastOfflineSync = longPreferencesKey("last_offline_sync_epoch_ms")
    private val keyOfflineItemCount = longPreferencesKey("offline_item_count")
    private val keyBundledCvSeeded = booleanPreferencesKey("bundled_cv_seeded")
    private val keyConnectedTeflSites = stringSetPreferencesKey("connected_tefl_sites")
    private val keyOnline24x7FastMode = booleanPreferencesKey("online_24x7_fast_mode")

    val prefsFlow: Flow<AutomationPrefs> = context.teflPrefs.data.map { p ->
        AutomationPrefs(
            aiJobManagerEnabled = p[keyAiManager] ?: true,
            autoReviewEnabled = p[keyAutoReview] ?: true,
            alertsEnabled = p[keyAlerts] ?: true,
            autoFetchHours = (p[keyInterval] ?: 6L).coerceIn(1L, 168L),
            lastFetchEpochMs = p[keyLastFetch] ?: 0L,
            lastReviewCount = (p[keyLastReviewCount] ?: 0L).toInt(),
            lastOfflineSyncEpochMs = p[keyLastOfflineSync] ?: 0L,
            offlineItemCount = (p[keyOfflineItemCount] ?: 0L).toInt(),
            bundledCvSeeded = p[keyBundledCvSeeded] ?: false,
            connectedTeflSites = p[keyConnectedTeflSites] ?: emptySet(),
            online24x7FastMode = p[keyOnline24x7FastMode] ?: true
        )
    }

    suspend fun getSnapshot(): AutomationPrefs = prefsFlow.first()

    suspend fun syncFromProfile(profile: UserProfile) {
        context.teflPrefs.edit { p ->
            p[keyAiManager] = profile.aiJobManagerEnabled
            p[keyAutoReview] = profile.autoReviewEnabled
            p[keyAlerts] = profile.alertsEnabled
            p[keyInterval] = profile.autoFetchHours.coerceIn(1L, 168L)
        }
    }

    suspend fun recordFetch(epochMs: Long, reviewedCount: Int) {
        context.teflPrefs.edit { p ->
            p[keyLastFetch] = epochMs
            p[keyLastReviewCount] = reviewedCount.toLong()
        }
    }

    suspend fun recordOfflineSync(epochMs: Long, itemCount: Int) {
        context.teflPrefs.edit { p ->
            p[keyLastOfflineSync] = epochMs
            p[keyOfflineItemCount] = itemCount.toLong()
        }
    }

    suspend fun setBundledCvSeeded(seeded: Boolean) {
        context.teflPrefs.edit { p ->
            p[keyBundledCvSeeded] = seeded
        }
    }

    suspend fun toggleConnectedTeflSite(siteId: String): Boolean {
        var isNowConnected = false
        context.teflPrefs.edit { p ->
            val current = (p[keyConnectedTeflSites] ?: emptySet()).toMutableSet()
            if (siteId in current) {
                current.remove(siteId)
                isNowConnected = false
            } else {
                current.add(siteId)
                isNowConnected = true
            }
            p[keyConnectedTeflSites] = current
        }
        return isNowConnected
    }

    suspend fun setOnline24x7FastMode(enabled: Boolean) {
        context.teflPrefs.edit { p ->
            p[keyOnline24x7FastMode] = enabled
        }
    }

    suspend fun clearAll(keepCvDismissed: Boolean = true) {
        context.teflPrefs.edit { p ->
            p.clear()
            if (keepCvDismissed) {
                p[keyBundledCvSeeded] = true
            }
        }
    }
}
