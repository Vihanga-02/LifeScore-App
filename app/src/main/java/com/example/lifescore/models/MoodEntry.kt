package com.example.lifescore.models

/**
 * Data class representing a mood journal entry
 */
data class MoodEntry(
    val id: String,
    val emoji: String,
    val moodName: String,
    val note: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val date: String
) {
    companion object {
        // Predefined mood options with emojis
        val MOOD_OPTIONS = listOf(
            Pair("😊", "Happy"),
            Pair("😢", "Sad"),
            Pair("😴", "Tired"),
            Pair("😤", "Angry"),
            Pair("😰", "Anxious"),
            Pair("🤗", "Excited"),
            Pair("😌", "Calm"),
            Pair("🤔", "Thoughtful"),
            Pair("😍", "Loved"),
            Pair("😎", "Confident")
        )
    }
}