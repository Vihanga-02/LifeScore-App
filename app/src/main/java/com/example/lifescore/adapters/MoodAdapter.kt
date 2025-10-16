package com.example.lifescore.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.lifescore.R
import com.example.lifescore.models.MoodEntry
import java.text.SimpleDateFormat
import java.util.*

/**
 * RecyclerView adapter for displaying mood entries with improved UI
 */
class MoodAdapter(
    private var moodEntries: List<MoodEntry>,
    private val onDeleteClick: (MoodEntry) -> Unit
) : RecyclerView.Adapter<MoodAdapter.MoodViewHolder>() {

    private val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MoodViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_mood, parent, false)
        return MoodViewHolder(view)
    }

    override fun onBindViewHolder(holder: MoodViewHolder, position: Int) {
        holder.bind(moodEntries[position])
    }

    override fun getItemCount(): Int = moodEntries.size

    /**
     * Update mood entries list and refresh UI
     */
    fun updateEntries(newEntries: List<MoodEntry>) {
        moodEntries = newEntries
        notifyDataSetChanged()
    }

    inner class MoodViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvMoodEmoji: TextView = itemView.findViewById(R.id.tv_mood_emoji)
        private val tvMoodName: TextView = itemView.findViewById(R.id.tv_mood_name)
        private val tvMoodDate: TextView = itemView.findViewById(R.id.tv_mood_date)
        private val tvMoodTime: TextView = itemView.findViewById(R.id.tv_mood_time)
        private val tvMoodNote: TextView = itemView.findViewById(R.id.tv_mood_note)
        private val btnDelete: ImageButton = itemView.findViewById(R.id.btn_delete_mood)

        fun bind(moodEntry: MoodEntry) {
            tvMoodEmoji.text = moodEntry.emoji
            tvMoodName.text = moodEntry.moodName
            tvMoodDate.text = moodEntry.date
            tvMoodTime.text = timeFormat.format(Date(moodEntry.timestamp))

            if (moodEntry.note.isNotEmpty()) {
                tvMoodNote.text = moodEntry.note
                tvMoodNote.visibility = View.VISIBLE
            } else {
                tvMoodNote.visibility = View.GONE
            }

            btnDelete.setOnClickListener {
                onDeleteClick(moodEntry)
            }
        }
    }
}