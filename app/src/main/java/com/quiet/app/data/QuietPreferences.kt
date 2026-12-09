package com.quiet.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "quiet_prefs")

/**
 * All of Quiet's state lives here.
 * No accounts. No servers. Just local preferences.
 */
class QuietPreferences(private val context: Context) {

    private val dataStore = context.dataStore

    companion object {
        private val LEARNED_RULES_KEY = stringPreferencesKey("learned_rules")
        private val QUIET_HOURS_ENABLED = booleanPreferencesKey("quiet_hours_enabled")
        private val QUIET_HOURS_START = intPreferencesKey("quiet_hours_start") // minutes from midnight
        private val QUIET_HOURS_END = intPreferencesKey("quiet_hours_end")
        private val FOCUS_ACTIVE = booleanPreferencesKey("focus_active")
        private val QUIETED_TODAY = intPreferencesKey("quieted_today")
        private val LAST_RESET_DAY = intPreferencesKey("last_reset_day")
    }

    // --- Learned rules (packageName -> QuietLevel name) ---
    val learnedRules: Flow<Map<String, QuietLevel>> = dataStore.data.map { prefs ->
        val raw = prefs[LEARNED_RULES_KEY] ?: ""
        if (raw.isBlank()) emptyMap()
        else {
            raw.split("|")
                .mapNotNull { entry ->
                    val parts = entry.split(":")
                    if (parts.size == 2) {
                        val level = try { QuietLevel.valueOf(parts[1]) } catch (e: Exception) { null }
                        if (level != null) parts[0] to level else null
                    } else null
                }
                .toMap()
        }
    }

    suspend fun saveLearnedRule(packageName: String, level: QuietLevel) {
        dataStore.edit { prefs ->
            val current = prefs[LEARNED_RULES_KEY] ?: ""
            val map = if (current.isBlank()) mutableMapOf()
            else current.split("|")
                .mapNotNull {
                    val p = it.split(":")
                    if (p.size == 2) p[0] to p[1] else null
                }.toMap().toMutableMap()

            map[packageName] = level.name
            prefs[LEARNED_RULES_KEY] = map.entries.joinToString("|") { "${it.key}:${it.value}" }
        }
    }

    // --- Quiet Hours ---
    val quietHoursEnabled: Flow<Boolean> = dataStore.data.map { it[QUIET_HOURS_ENABLED] ?: true }
    val quietHoursStart: Flow<Int> = dataStore.data.map { it[QUIET_HOURS_START] ?: (22 * 60) } // 22:00
    val quietHoursEnd: Flow<Int> = dataStore.data.map { it[QUIET_HOURS_END] ?: (7 * 60) }     // 07:00

    suspend fun setQuietHours(enabled: Boolean, startMinutes: Int, endMinutes: Int) {
        dataStore.edit {
            it[QUIET_HOURS_ENABLED] = enabled
            it[QUIET_HOURS_START] = startMinutes
            it[QUIET_HOURS_END] = endMinutes
        }
    }

    // --- Focus ---
    val isFocusActive: Flow<Boolean> = dataStore.data.map { it[FOCUS_ACTIVE] ?: false }

    suspend fun setFocusActive(active: Boolean) {
        dataStore.edit { it[FOCUS_ACTIVE] = active }
    }

    // --- Simple daily counter ---
    val quietedToday: Flow<Int> = dataStore.data.map { it[QUIETED_TODAY] ?: 0 }

    suspend fun incrementQuieted() {
        dataStore.edit { prefs ->
            val today = java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_YEAR)
            val lastDay = prefs[LAST_RESET_DAY] ?: -1
            if (today != lastDay) {
                prefs[QUIETED_TODAY] = 1
                prefs[LAST_RESET_DAY] = today
            } else {
                prefs[QUIETED_TODAY] = (prefs[QUIETED_TODAY] ?: 0) + 1
            }
        }
    }
}
