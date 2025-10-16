package com.example.lifescore.models

/**
 * Data class representing a daily habit
 */
data class Habit(
    val id: String,
    val name: String,
    val description: String,
    val targetCount: Int = 1,
    val currentCount: Int = 0,
    val isCompleted: Boolean = false,
    val createdDate: Long = System.currentTimeMillis()
) {
    /**
     * Calculate completion percentage
     */
    fun getCompletionPercentage(): Int {
        return if (targetCount > 0) {
            ((currentCount.toFloat() / targetCount) * 100).toInt().coerceAtMost(100)
        } else 0
    }

    /**
     * Check if habit is completed for today
     */
    fun isCompletedToday(): Boolean {
        return currentCount >= targetCount
    }
}