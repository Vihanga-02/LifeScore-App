package com.example.lifescore.adapters

import android.animation.ObjectAnimator
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
// Removed: import com.mikhaellopez.circularprogressbar.CircularProgressBar
import com.example.lifescore.R
import com.example.lifescore.models.Habit

/**
 * RecyclerView adapter for displaying habits on home screen
 */
class HomeHabitAdapter(
    private var habits: List<Habit>
) : RecyclerView.Adapter<HomeHabitAdapter.HomeHabitViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HomeHabitViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_home_habit, parent, false)
        return HomeHabitViewHolder(view)
    }

    override fun onBindViewHolder(holder: HomeHabitViewHolder, position: Int) {
        holder.bind(habits[position])
    }

    override fun getItemCount(): Int = habits.size

    /**
     * Update habits list and refresh UI
     */
    fun updateHabits(newHabits: List<Habit>) {
        habits = newHabits
        notifyDataSetChanged()
    }

    inner class HomeHabitViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvHabitName: TextView = itemView.findViewById(R.id.tv_home_habit_name)
        private val tvProgress: TextView = itemView.findViewById(R.id.tv_home_progress)
        // Changed type from CircularProgressBar to standard ProgressBar
        private val circularProgress: ProgressBar = itemView.findViewById(R.id.circular_progress_habit)

        fun bind(habit: Habit) {
            tvHabitName.text = habit.name

            val progress = habit.getCompletionPercentage()
            tvProgress.text = "${habit.currentCount}/${habit.targetCount}"

            // 1. Set Max
            circularProgress.max = 100

            // 2. Animate progress using ObjectAnimator (replaces setProgressWithAnimation)
            val currentProgress = circularProgress.progress
            val animation = ObjectAnimator.ofInt(circularProgress, "progress", currentProgress, progress)
            animation.duration = 800L // Duration in milliseconds
            animation.start()

            // 3. Dynamic Color Change (must be done in code since we use a static drawable)
            val colorResId = if (habit.isCompletedToday()) {
                R.color.success // Use success color for completed
            } else {
                R.color.primary // Use primary color otherwise
            }

            // Apply a color filter to the progress drawable
            val color = ContextCompat.getColor(itemView.context, colorResId)
            circularProgress.progressDrawable.colorFilter = PorterDuffColorFilter(color, PorterDuff.Mode.SRC_IN)
        }
    }
}
