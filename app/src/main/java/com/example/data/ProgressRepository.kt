package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.ActivityId
import com.example.model.ProgressState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.brightSheetDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "brightsheet_progress_v1"
)

class ProgressRepository(private val context: Context) {

    private object Keys {
        val CHILD_NAME = stringPreferencesKey("child_name")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val PARENT_PIN = stringPreferencesKey("parent_pin")
        val COMPLETED_JSON = stringPreferencesKey("completed_levels_json")
        val UNLOCKED_JSON = stringPreferencesKey("unlocked_levels_json")
        val SIGNATURES_JSON = stringPreferencesKey("used_signatures_json")
        val SUB_ITEMS_JSON = stringPreferencesKey("used_subitems_json")
        val TIME_SPENT_JSON = stringPreferencesKey("time_spent_json")
        val ATTEMPTS_JSON = stringPreferencesKey("activity_attempts_json")
        val SUCCESSES_JSON = stringPreferencesKey("activity_successes_json")
    }

    val progressFlow: Flow<ProgressState> = context.brightSheetDataStore.data.map { prefs ->
        ProgressState(
            childName = prefs[Keys.CHILD_NAME] ?: "",
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            parentPin = prefs[Keys.PARENT_PIN] ?: "1234",
            completedLevels = parseLevelMap(prefs[Keys.COMPLETED_JSON]),
            unlockedUpTo = parseUnlockedMap(prefs[Keys.UNLOCKED_JSON]),
            usedSignatures = parseStringSetMap(prefs[Keys.SIGNATURES_JSON]),
            usedSubItemSignatures = parseStringSetMap(prefs[Keys.SUB_ITEMS_JSON]),
            timeSpentSeconds = parseIntMap(prefs[Keys.TIME_SPENT_JSON]),
            activityAttempts = parseIntMap(prefs[Keys.ATTEMPTS_JSON]),
            activitySuccesses = parseIntMap(prefs[Keys.SUCCESSES_JSON]),
            isLoaded = true,
        )
    }

    suspend fun setChildName(name: String) {
        context.brightSheetDataStore.edit { it[Keys.CHILD_NAME] = name.take(24) }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.brightSheetDataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setParentPin(pin: String) {
        context.brightSheetDataStore.edit { it[Keys.PARENT_PIN] = pin.take(6) }
    }

    suspend fun recordActivitySession(
        activityId: ActivityId,
        secondsElapsed: Int,
        passed: Boolean,
        currentTimeSpent: Map<ActivityId, Int>,
        currentAttempts: Map<ActivityId, Int>,
        currentSuccesses: Map<ActivityId, Int>,
    ) {
        val newTime = currentTimeSpent.toMutableMap()
        newTime[activityId] = (newTime[activityId] ?: 0) + secondsElapsed.coerceAtLeast(0)

        val newAttempts = currentAttempts.toMutableMap()
        newAttempts[activityId] = (newAttempts[activityId] ?: 0) + 1

        val newSuccesses = currentSuccesses.toMutableMap()
        if (passed) {
            newSuccesses[activityId] = (newSuccesses[activityId] ?: 0) + 1
        }

        context.brightSheetDataStore.edit { prefs ->
            prefs[Keys.TIME_SPENT_JSON] = encodeIntMap(newTime)
            prefs[Keys.ATTEMPTS_JSON] = encodeIntMap(newAttempts)
            prefs[Keys.SUCCESSES_JSON] = encodeIntMap(newSuccesses)
        }
    }

    suspend fun saveCompletedAndUnlock(
        completedLevels: Map<ActivityId, Set<Int>>,
        unlockedUpTo: Map<ActivityId, Int>,
        usedSignatures: Map<ActivityId, Set<String>>,
        usedSubItems: Map<ActivityId, Set<String>>,
    ) {
        context.brightSheetDataStore.edit { prefs ->
            prefs[Keys.COMPLETED_JSON] = encodeLevelMap(completedLevels)
            prefs[Keys.UNLOCKED_JSON] = encodeUnlockedMap(unlockedUpTo)
            prefs[Keys.SIGNATURES_JSON] = encodeStringSetMap(usedSignatures)
            prefs[Keys.SUB_ITEMS_JSON] = encodeStringSetMap(usedSubItems)
        }
    }

    suspend fun saveUsedSignatures(
        usedSignatures: Map<ActivityId, Set<String>>,
        usedSubItems: Map<ActivityId, Set<String>>,
    ) {
        context.brightSheetDataStore.edit { prefs ->
            prefs[Keys.SIGNATURES_JSON] = encodeStringSetMap(usedSignatures)
            prefs[Keys.SUB_ITEMS_JSON] = encodeStringSetMap(usedSubItems)
        }
    }

    suspend fun resetAllProgress() {
        context.brightSheetDataStore.edit { prefs ->
            val keepSound = prefs[Keys.SOUND_ENABLED] ?: true
            val keepName = prefs[Keys.CHILD_NAME] ?: ""
            val keepPin = prefs[Keys.PARENT_PIN] ?: "1234"
            prefs.clear()
            prefs[Keys.SOUND_ENABLED] = keepSound
            prefs[Keys.CHILD_NAME] = keepName
            prefs[Keys.PARENT_PIN] = keepPin
        }
    }

    private fun parseLevelMap(raw: String?): Map<ActivityId, Set<Int>> {
        if (raw.isNullOrBlank()) return emptyMap()
        return try {
            val obj = JSONObject(raw)
            val result = mutableMapOf<ActivityId, Set<Int>>()
            for (activity in ActivityId.entries) {
                val arr = obj.optJSONArray(activity.name) ?: continue
                val set = mutableSetOf<Int>()
                for (i in 0 until arr.length()) {
                    set.add(arr.getInt(i))
                }
                result[activity] = set
            }
            result
        } catch (_: Throwable) {
            emptyMap()
        }
    }

    private fun encodeLevelMap(map: Map<ActivityId, Set<Int>>): String {
        val obj = JSONObject()
        map.forEach { (id, levels) ->
            val arr = JSONArray()
            levels.sorted().forEach { arr.put(it) }
            obj.put(id.name, arr)
        }
        return obj.toString()
    }

    private fun parseUnlockedMap(raw: String?): Map<ActivityId, Int> {
        val defaults = ActivityId.entries.associateWith { 1 }.toMutableMap()
        if (raw.isNullOrBlank()) return defaults
        return try {
            val obj = JSONObject(raw)
            for (activity in ActivityId.entries) {
                if (obj.has(activity.name)) {
                    defaults[activity] = obj.getInt(activity.name).coerceIn(1, ActivityId.LEVELS_PER_ACTIVITY)
                }
            }
            defaults
        } catch (_: Throwable) {
            defaults
        }
    }

    private fun encodeUnlockedMap(map: Map<ActivityId, Int>): String {
        val obj = JSONObject()
        ActivityId.entries.forEach { id ->
            obj.put(id.name, (map[id] ?: 1).coerceIn(1, ActivityId.LEVELS_PER_ACTIVITY))
        }
        return obj.toString()
    }

    private fun parseIntMap(raw: String?): Map<ActivityId, Int> {
        if (raw.isNullOrBlank()) return emptyMap()
        return try {
            val obj = JSONObject(raw)
            val result = mutableMapOf<ActivityId, Int>()
            for (activity in ActivityId.entries) {
                if (obj.has(activity.name)) {
                    result[activity] = obj.getInt(activity.name)
                }
            }
            result
        } catch (_: Throwable) {
            emptyMap()
        }
    }

    private fun encodeIntMap(map: Map<ActivityId, Int>): String {
        val obj = JSONObject()
        map.forEach { (id, v) -> obj.put(id.name, v) }
        return obj.toString()
    }

    private fun parseStringSetMap(raw: String?): Map<ActivityId, Set<String>> {
        if (raw.isNullOrBlank()) return emptyMap()
        return try {
            val obj = JSONObject(raw)
            val result = mutableMapOf<ActivityId, Set<String>>()
            for (activity in ActivityId.entries) {
                val arr = obj.optJSONArray(activity.name) ?: continue
                val set = mutableSetOf<String>()
                for (i in 0 until arr.length()) {
                    set.add(arr.getString(i))
                }
                result[activity] = set
            }
            result
        } catch (_: Throwable) {
            emptyMap()
        }
    }

    private fun encodeStringSetMap(map: Map<ActivityId, Set<String>>): String {
        val obj = JSONObject()
        map.forEach { (id, set) ->
            val arr = JSONArray()
            set.toList().takeLast(200).forEach { arr.put(it) }
            obj.put(id.name, arr)
        }
        return obj.toString()
    }
}
