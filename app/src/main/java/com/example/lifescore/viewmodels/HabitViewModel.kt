package com.example.lifescore.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.lifescore.models.Habit
import com.example.lifescore.utils.SharedPrefsManager
import com.example.lifescore.widget.HabitWidgetProvider

/**
 * ViewModel for managing habit data with LiveData
 */
class HabitViewModel(application: Application) : AndroidViewModel(application) {

    private val sharedPrefsManager = SharedPrefsManager(application)

    private val _habits = MutableLiveData<List<Habit>>()
    val habits: LiveData<List<Habit>> = _habits

    /**
     * Load habits from SharedPreferences
     */
    fun loadHabits() {
        val savedHabits = sharedPrefsManager.loadHabits()
        _habits.value = savedHabits
    }

    /**
     * Add new habit
     */
    fun addHabit(habit: Habit) {
        val currentHabits = _habits.value?.toMutableList() ?: mutableListOf()
        currentHabits.add(habit)
        _habits.value = currentHabits
        saveHabits()
    }

    /**
     * Update existing habit
     */
    fun updateHabit(updatedHabit: Habit) {
        val currentHabits = _habits.value?.toMutableList() ?: return
        val index = currentHabits.indexOfFirst { it.id == updatedHabit.id }
        if (index != -1) {
            currentHabits[index] = updatedHabit
            _habits.value = currentHabits
            saveHabits()
        }
    }

    /**
     * Delete habit
     */
    fun deleteHabit(habitId: String) {
        val currentHabits = _habits.value?.toMutableList() ?: return
        currentHabits.removeAll { it.id == habitId }
        _habits.value = currentHabits
        saveHabits()
    }

    /**
     * Increment habit progress
     */
    fun incrementHabit(habitId: String) {
        val currentHabits = _habits.value?.toMutableList() ?: return
        val index = currentHabits.indexOfFirst { it.id == habitId }
        if (index != -1) {
            val habit = currentHabits[index]
            val updatedHabit = habit.copy(
                currentCount = habit.currentCount + 1,
                isCompleted = (habit.currentCount + 1) >= habit.targetCount
            )
            currentHabits[index] = updatedHabit
            _habits.value = currentHabits
            saveHabits()
        }
    }

    /**
     * Save habits to SharedPreferences
     */
    private fun saveHabits() {
        _habits.value?.let { habits ->
            sharedPrefsManager.saveHabits(habits)
            // Update home-screen widget when habits change
            HabitWidgetProvider.updateAllWidgets(getApplication())
        }
    }

    /**
     * Get today's completion percentage
     */
    fun getTodayCompletionPercentage(): Int {
        val habits = _habits.value ?: return 0
        if (habits.isEmpty()) return 0

        val completedHabits = habits.count { it.isCompletedToday() }
        return ((completedHabits.toFloat() / habits.size.toFloat()) * 100).toInt()
    }
}