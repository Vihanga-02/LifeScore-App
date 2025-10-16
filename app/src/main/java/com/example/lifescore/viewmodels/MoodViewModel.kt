package com.example.lifescore.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.lifescore.models.MoodEntry
import com.example.lifescore.utils.SharedPrefsManager

/**
 * ViewModel for managing mood data with LiveData
 */
class MoodViewModel(application: Application) : AndroidViewModel(application) {

    private val sharedPrefsManager = SharedPrefsManager(application)

    private val _moodEntries = MutableLiveData<List<MoodEntry>>()
    val moodEntries: LiveData<List<MoodEntry>> = _moodEntries

    /**
     * Load mood entries from SharedPreferences
     */
    fun loadMoodEntries() {
        val savedEntries = sharedPrefsManager.loadMoodEntries()
        _moodEntries.value = savedEntries.sortedByDescending { it.timestamp }
    }

    /**
     * Add new mood entry
     */
    fun addMoodEntry(moodEntry: MoodEntry) {
        val currentEntries = _moodEntries.value?.toMutableList() ?: mutableListOf()
        currentEntries.add(0, moodEntry) // Add to beginning
        _moodEntries.value = currentEntries
        saveMoodEntries()
    }

    /**
     * Delete mood entry
     */
    fun deleteMoodEntry(entryId: String) {
        val currentEntries = _moodEntries.value?.toMutableList() ?: return
        currentEntries.removeAll { it.id == entryId }
        _moodEntries.value = currentEntries
        saveMoodEntries()
    }

    /**
     * Save mood entries to SharedPreferences
     */
    private fun saveMoodEntries() {
        _moodEntries.value?.let { entries ->
            sharedPrefsManager.saveMoodEntries(entries)
        }
    }

    /**
     * Get mood entries for specific date range
     */
    fun getMoodEntriesForDateRange(startDate: Long, endDate: Long): List<MoodEntry> {
        return _moodEntries.value?.filter {
            it.timestamp in startDate..endDate
        } ?: emptyList()
    }

    /**
     * Get average mood for today
     */
    fun getTodayAverageMood(): Float {
        val today = System.currentTimeMillis()
        val startOfDay = today - (today % (24 * 60 * 60 * 1000))
        val endOfDay = startOfDay + (24 * 60 * 60 * 1000)

        val todayMoods = getMoodEntriesForDateRange(startOfDay, endOfDay)

        return if (todayMoods.isNotEmpty()) {
            todayMoods.map { getMoodValue(it.moodName) }.average().toFloat()
        } else {
            5f // Neutral mood
        }
    }

    /**
     * Convert mood name to numeric value
     */
    private fun getMoodValue(moodName: String): Int {
        return when (moodName.lowercase()) {
            "happy" -> 9
            "excited" -> 8
            "confident" -> 8
            "loved" -> 9
            "calm" -> 7
            "thoughtful" -> 6
            "tired" -> 4
            "sad" -> 2
            "angry" -> 1
            "anxious" -> 3
            else -> 5 // Neutral
        }
    }
}