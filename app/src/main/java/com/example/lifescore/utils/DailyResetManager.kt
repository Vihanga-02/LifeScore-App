package com.example.lifescore.utils

import android.content.Context
import android.content.SharedPreferences
import java.text.SimpleDateFormat
import java.util.*

/**
 * Manager for handling daily resets of habits and water consumption
 */
class DailyResetManager(private val context: Context) {

    private val sharedPrefs: SharedPreferences =
        context.getSharedPreferences("daily_reset_prefs", Context.MODE_PRIVATE)
    private val sharedPrefsManager = SharedPrefsManager(context)
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    companion object {
        private const val KEY_LAST_RESET_DATE = "last_reset_date"
    }

    /**
     * Check if we need to reset data for a new day
     */
    fun checkAndResetIfNewDay() {
        val today = dateFormat.format(Date())
        val lastResetDate = sharedPrefs.getString(KEY_LAST_RESET_DATE, "")

        if (lastResetDate != today) {
            performDailyReset()
            sharedPrefs.edit().putString(KEY_LAST_RESET_DATE, today).apply()
        }
    }

    /**
     * Perform the actual daily reset
     */
    private fun performDailyReset() {
        // Reset habit progress
        resetHabits()

        // Reset water consumption
        resetWaterConsumption()
    }

    /**
     * Reset all habits' current count to 0
     */
    private fun resetHabits() {
        val habits = sharedPrefsManager.loadHabits()
        val resetHabits = habits.map { habit ->
            habit.copy(
                currentCount = 0,
                isCompleted = false
            )
        }
        sharedPrefsManager.saveHabits(resetHabits)
    }

    /**
     * Reset water consumption to 0
     */
    private fun resetWaterConsumption() {
        val currentGoal = sharedPrefsManager.getDailyWaterGoal()
        sharedPrefsManager.saveWaterData(currentGoal, 0) // Reset consumed to 0
    }
}