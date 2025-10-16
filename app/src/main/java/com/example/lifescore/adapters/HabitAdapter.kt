package com.example.lifescore.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ProgressBar
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.lifescore.R
import com.example.lifescore.models.Habit

/**
 * RecyclerView adapter for displaying habits with improved UI
 */
class HabitAdapter(
    private var habits: List<Habit>,
    private val onHabitAction: (Habit, Action) -> Unit
) : RecyclerView.Adapter<HabitAdapter.HabitViewHolder>() {

    enum class Action {
        INCREMENT, EDIT, DELETE
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HabitViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_habit, parent, false)
        return HabitViewHolder(view)
    }

    override fun onBindViewHolder(holder: HabitViewHolder, position: Int) {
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

    inner class HabitViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvHabitName: TextView = itemView.findViewById(R.id.tv_habit_name)
        private val tvHabitDescription: TextView = itemView.findViewById(R.id.tv_habit_description)
        private val tvProgress: TextView = itemView.findViewById(R.id.tv_progress)
        private val progressBar: ProgressBar = itemView.findViewById(R.id.progress_bar)
        private val btnIncrement: ImageButton = itemView.findViewById(R.id.btn_increment)
        private val btnEdit: ImageButton = itemView.findViewById(R.id.btn_edit)
        private val btnDelete: ImageButton = itemView.findViewById(R.id.btn_delete)

        fun bind(habit: Habit) {
            tvHabitName.text = habit.name
            tvHabitDescription.text = habit.description

            val progress = habit.getCompletionPercentage()
            tvProgress.text = "${habit.currentCount}/${habit.targetCount} ($progress%)"
            progressBar.progress = progress

            // Determine if the habit is completed
            val isCompleted = habit.currentCount >= habit.targetCount

            // --- START FIX: Disable increment button if 100% complete ---
            btnIncrement.isEnabled = !isCompleted

            if (isCompleted) {
                // Dim the button visually and set color to gray
                btnIncrement.alpha = 0.4f
                btnIncrement.setColorFilter(itemView.context.getColor(R.color.text_secondary))
            } else {
                // Full visibility and primary color when active
                btnIncrement.alpha = 1.0f
                btnIncrement.setColorFilter(itemView.context.getColor(R.color.primary))
            }
            // --- END FIX ---


            // Change text colors based on completion
            if (isCompleted) {
                tvHabitName.setTextColor(itemView.context.getColor(R.color.success))
                tvProgress.setTextColor(itemView.context.getColor(R.color.success))
            } else {
                tvHabitName.setTextColor(itemView.context.getColor(R.color.text_primary))
                tvProgress.setTextColor(itemView.context.getColor(R.color.text_secondary))
            }

            // Setup click listeners
            btnIncrement.setOnClickListener {
                // Action will only fire if the button is enabled (and thus not completed)
                if (!isCompleted) {
                    onHabitAction(habit, Action.INCREMENT)
                }
            }

            btnEdit.setOnClickListener {
                onHabitAction(habit, Action.EDIT)
            }

            btnDelete.setOnClickListener {
                onHabitAction(habit, Action.DELETE)
            }
        }
    }
}