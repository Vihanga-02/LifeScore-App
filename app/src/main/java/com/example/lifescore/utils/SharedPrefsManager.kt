package com.example.lifescore.utils

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.example.lifescore.models.Habit
import com.example.lifescore.models.MoodEntry

/**
 * Manager class for handling SharedPreferences operations
 */
class SharedPrefsManager(context: Context) {

    private val sharedPrefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val gson = Gson()

    companion object {
        private const val PREFS_NAME = "lifescore_app_prefs"
        private const val KEY_HABITS = "habits"
        private const val KEY_MOOD_ENTRIES = "mood_entries"
        private const val KEY_HYDRATION_INTERVAL = "hydration_interval"
        private const val KEY_HYDRATION_ENABLED = "hydration_enabled"
        private const val KEY_DAILY_WATER_GOAL = "daily_water_goal"
        private const val KEY_WATER_CONSUMED = "water_consumed"
    }

    /**
     * Save habits list to SharedPreferences
     */
    fun saveHabits(habits: List<Habit>) {
        val json = gson.toJson(habits)
        sharedPrefs.edit().putString(KEY_HABITS, json).apply()
    }

    /**
     * Load habits list from SharedPreferences
     */
    fun loadHabits(): List<Habit> {
        val json = sharedPrefs.getString(KEY_HABITS, null)
        return if (json != null) {
            val type = object : TypeToken<List<Habit>>() {}.type
            gson.fromJson(json, type)
        } else {
            emptyList()
        }
    }

    /**
     * Save mood entries list to SharedPreferences
     */
    fun saveMoodEntries(entries: List<MoodEntry>) {
        val json = gson.toJson(entries)
        sharedPrefs.edit().putString(KEY_MOOD_ENTRIES, json).apply()
    }

    /**
     * Load mood entries list from SharedPreferences
     */
    fun loadMoodEntries(): List<MoodEntry> {
        val json = sharedPrefs.getString(KEY_MOOD_ENTRIES, null)
        return if (json != null) {
            val type = object : TypeToken<List<MoodEntry>>() {}.type
            gson.fromJson(json, type)
        } else {
            emptyList()
        }
    }

    /**
     * Save hydration reminder settings
     */
    fun saveHydrationSettings(intervalMinutes: Int, enabled: Boolean) {
        sharedPrefs.edit()
            .putInt(KEY_HYDRATION_INTERVAL, intervalMinutes)
            .putBoolean(KEY_HYDRATION_ENABLED, enabled)
            .apply()
    }

    /**
     * Get hydration interval in minutes
     */
    fun getHydrationInterval(): Int {
        return sharedPrefs.getInt(KEY_HYDRATION_INTERVAL, 60) // Default 1 hour
    }

    /**
     * Check if hydration reminders are enabled
     */
    fun isHydrationEnabled(): Boolean {
        return sharedPrefs.getBoolean(KEY_HYDRATION_ENABLED, true)
    }

    /**
     * Save daily water goal and consumed amount
     */
    fun saveWaterData(goal: Int, consumed: Int) {
        sharedPrefs.edit()
            .putInt(KEY_DAILY_WATER_GOAL, goal)
            .putInt(KEY_WATER_CONSUMED, consumed)
            .apply()
    }

    /**
     * Get daily water goal
     */
    fun getDailyWaterGoal(): Int {
        return sharedPrefs.getInt(KEY_DAILY_WATER_GOAL, 8) // Default 8 glasses
    }

    /**
     * Get water consumed today
     */
    fun getWaterConsumed(): Int {
        return sharedPrefs.getInt(KEY_WATER_CONSUMED, 0)
    }
}