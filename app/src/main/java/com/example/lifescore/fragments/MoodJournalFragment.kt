package com.example.lifescore.fragments

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.GridLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.example.lifescore.R
import com.example.lifescore.adapters.MoodAdapter
import com.example.lifescore.models.MoodEntry
import com.example.lifescore.viewmodels.MoodViewModel
import java.text.SimpleDateFormat
import java.util.*

/**
 * Fragment for mood journaling with emoji selector and ViewModel
 */
class MoodJournalFragment : Fragment() {

    private lateinit var moodViewModel: MoodViewModel
    private lateinit var recyclerView: RecyclerView
    private lateinit var moodAdapter: MoodAdapter
    private lateinit var fabAddMood: FloatingActionButton
    private lateinit var btnShareMood: MaterialButton
    private lateinit var emptyStateView: View
    private val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_mood_journal, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Initialize ViewModel
        moodViewModel = ViewModelProvider(this)[MoodViewModel::class.java]

        // Setup RecyclerView
        setupRecyclerView(view)

        // Setup buttons
        setupButtons(view)

        // Initialize empty state view
        emptyStateView = view.findViewById(R.id.empty_state_mood)

        // Observe data and load mood entries
        observeData()
    }

    /**
     * Setup RecyclerView with adapter
     */
    private fun setupRecyclerView(view: View) {
        recyclerView = view.findViewById(R.id.recycler_moods)
        moodAdapter = MoodAdapter(emptyList()) { moodEntry ->
            deleteMoodEntry(moodEntry)
        }

        recyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = moodAdapter
        }
    }

    /**
     * Setup buttons
     */
    private fun setupButtons(view: View) {
        fabAddMood = view.findViewById(R.id.fab_add_mood)
        btnShareMood = view.findViewById(R.id.btn_share_mood)

        fabAddMood.setOnClickListener {
            showAddMoodDialog()
        }

        btnShareMood.setOnClickListener {
            shareMoodSummary()
        }
    }

    /**
     * Observe data changes from ViewModel
     */
    private fun observeData() {
        moodViewModel.moodEntries.observe(viewLifecycleOwner) { entries ->
            moodAdapter.updateEntries(entries)

            // Show/hide empty state
            if (entries.isEmpty()) {
                emptyStateView.visibility = View.VISIBLE
                recyclerView.visibility = View.GONE
            } else {
                emptyStateView.visibility = View.GONE
                recyclerView.visibility = View.VISIBLE
            }
        }

        // Load mood entries
        moodViewModel.loadMoodEntries()
    }

    /**
     * Show dialog to add new mood entry
     */
    private fun showAddMoodDialog() {
        val dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_add_mood, null)
        val gridMoods = dialogView.findViewById<GridLayout>(R.id.grid_moods)
        val etNote = dialogView.findViewById<EditText>(R.id.et_mood_note)

        var selectedMood: Pair<String, String>? = null

        // Create mood buttons
        MoodEntry.MOOD_OPTIONS.forEach { mood ->
            val button = MaterialButton(requireContext()).apply {
                text = "${mood.first} ${mood.second}"
                setOnClickListener {
                    selectedMood = mood
                    // Update button states
                    for (i in 0 until gridMoods.childCount) {
                        val child = gridMoods.getChildAt(i) as MaterialButton
                        child.isSelected = child == this
                    }
                }
            }
            gridMoods.addView(button)
        }

        AlertDialog.Builder(requireContext())
            .setTitle("How are you feeling?")
            .setView(dialogView)
            .setPositiveButton("Save") { _, _ ->
                selectedMood?.let { mood ->
                    val note = etNote.text.toString().trim()
                    val newEntry = MoodEntry(
                        id = UUID.randomUUID().toString(),
                        emoji = mood.first,
                        moodName = mood.second,
                        note = note,
                        date = dateFormat.format(Date())
                    )

                    moodViewModel.addMoodEntry(newEntry)
                    Toast.makeText(context, getString(R.string.mood_saved) + " ${mood.first}", Toast.LENGTH_SHORT).show()
                } ?: run {
                    Toast.makeText(context, getString(R.string.select_mood_error), Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    /**
     * Delete mood entry with confirmation
     */
    private fun deleteMoodEntry(moodEntry: MoodEntry) {
        AlertDialog.Builder(requireContext())
            .setTitle("Delete Mood Entry")
            .setMessage(getString(R.string.delete_mood_message))
            .setPositiveButton("Delete") { _, _ ->
                moodViewModel.deleteMoodEntry(moodEntry.id)
                Toast.makeText(context, getString(R.string.mood_deleted), Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    /**
     * Share mood summary using implicit intent
     */
    private fun shareMoodSummary() {
        val entries = moodViewModel.moodEntries.value ?: emptyList()
        if (entries.isEmpty()) {
            Toast.makeText(context, getString(R.string.no_mood_entries), Toast.LENGTH_SHORT).show()
            return
        }

        val recentEntries = entries.take(7) // Last 7 entries
        val summary = buildString {
            appendLine(getString(R.string.mood_summary_title))
            appendLine("========================")
            appendLine()

            recentEntries.forEach { entry ->
                appendLine("${entry.date}: ${entry.emoji} ${entry.moodName}")
                if (entry.note.isNotEmpty()) {
                    appendLine("Note: ${entry.note}")
                }
                appendLine()
            }

            appendLine(getString(R.string.mood_summary_footer))
        }

        val shareIntent = Intent().apply {
            action = Intent.ACTION_SEND
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, summary)
            putExtra(Intent.EXTRA_SUBJECT, "My Mood Journal Summary")
        }

        startActivity(Intent.createChooser(shareIntent, "Share Mood Summary"))
    }
}