package com.example.lifescore.fragments

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.example.lifescore.R
import com.example.lifescore.adapters.HabitAdapter
import com.example.lifescore.models.Habit
import com.example.lifescore.viewmodels.HabitViewModel
import com.example.lifescore.widget.HabitWidgetProvider
import java.util.*

/**
 * Fragment for managing daily habits with ViewModel
 */
class HabitsFragment : Fragment() {

    private lateinit var habitViewModel: HabitViewModel
    private lateinit var recyclerView: RecyclerView
    private lateinit var habitAdapter: HabitAdapter
    private lateinit var fabAddHabit: FloatingActionButton
    private lateinit var emptyStateView: View

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_habits, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Initialize ViewModel
        habitViewModel = ViewModelProvider(this)[HabitViewModel::class.java]

        // Setup RecyclerView
        setupRecyclerView(view)

        // Setup FAB
        setupFAB(view)

        // Initialize empty state view
        emptyStateView = view.findViewById(R.id.empty_state)

        // Observe data and load habits
        observeData()
    }

    /**
     * Setup RecyclerView with adapter
     */
    private fun setupRecyclerView(view: View) {
        recyclerView = view.findViewById(R.id.recycler_habits)
        habitAdapter = HabitAdapter(emptyList()) { habit, action ->
            when (action) {
                HabitAdapter.Action.INCREMENT -> incrementHabit(habit)
                HabitAdapter.Action.EDIT -> editHabit(habit)
                HabitAdapter.Action.DELETE -> deleteHabit(habit)
            }
        }

        recyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = habitAdapter
        }
    }

    /**
     * Setup Floating Action Button
     */
    private fun setupFAB(view: View) {
        fabAddHabit = view.findViewById(R.id.fab_add_habit)
        fabAddHabit.setOnClickListener {
            showAddHabitDialog()
        }
    }

    /**
     * Observe data changes from ViewModel
     */
    private fun observeData() {
        habitViewModel.habits.observe(viewLifecycleOwner) { habits ->
            habitAdapter.updateHabits(habits)

            // Show/hide empty state
            if (habits.isEmpty()) {
                emptyStateView.visibility = View.VISIBLE
                recyclerView.visibility = View.GONE
            } else {
                emptyStateView.visibility = View.GONE
                recyclerView.visibility = View.VISIBLE
            }
        }

        // Load habits
        habitViewModel.loadHabits()
    }

    /**
     * Show dialog to add new habit
     */
    private fun showAddHabitDialog() {
        val dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_add_habit, null)
        val etHabitName = dialogView.findViewById<EditText>(R.id.et_habit_name)
        val etHabitDescription = dialogView.findViewById<EditText>(R.id.et_habit_description)
        val etTargetCount = dialogView.findViewById<EditText>(R.id.et_target_count)

        AlertDialog.Builder(requireContext())
            .setTitle("Add New Habit")
            .setView(dialogView)
            .setPositiveButton("Add") { _, _ ->
                val name = etHabitName.text.toString().trim()
                val description = etHabitDescription.text.toString().trim()
                val targetCount = etTargetCount.text.toString().toIntOrNull() ?: 1

                if (name.isNotEmpty()) {
                    val newHabit = Habit(
                        id = UUID.randomUUID().toString(),
                        name = name,
                        description = description,
                        targetCount = targetCount
                    )
                    habitViewModel.addHabit(newHabit)
                    Toast.makeText(context, getString(R.string.habit_added), Toast.LENGTH_SHORT).show()
                    // Update widget
                    HabitWidgetProvider.updateAllWidgets(requireContext())
                } else {
                    Toast.makeText(context, getString(R.string.enter_habit_name), Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    /**
     * Increment habit progress
     */
    private fun incrementHabit(habit: Habit) {
        habitViewModel.incrementHabit(habit.id)
        if ((habit.currentCount + 1) >= habit.targetCount) {
            Toast.makeText(context, getString(R.string.habit_completed), Toast.LENGTH_SHORT).show()
        }
        // Update widget
        HabitWidgetProvider.updateAllWidgets(requireContext())
    }

    /**
     * Edit existing habit
     */
    private fun editHabit(habit: Habit) {
        val dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_add_habit, null)
        val etHabitName = dialogView.findViewById<EditText>(R.id.et_habit_name)
        val etHabitDescription = dialogView.findViewById<EditText>(R.id.et_habit_description)
        val etTargetCount = dialogView.findViewById<EditText>(R.id.et_target_count)

        // Pre-fill with existing data
        etHabitName.setText(habit.name)
        etHabitDescription.setText(habit.description)
        etTargetCount.setText(habit.targetCount.toString())

        AlertDialog.Builder(requireContext())
            .setTitle("Edit Habit")
            .setView(dialogView)
            .setPositiveButton("Update") { _, _ ->
                val name = etHabitName.text.toString().trim()
                val description = etHabitDescription.text.toString().trim()
                val targetCount = etTargetCount.text.toString().toIntOrNull() ?: 1

                if (name.isNotEmpty()) {
                    val updatedHabit = habit.copy(
                        name = name,
                        description = description,
                        targetCount = targetCount
                    )
                    habitViewModel.updateHabit(updatedHabit)
                    Toast.makeText(context, getString(R.string.habit_updated), Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    /**
     * Delete habit with confirmation
     */
    private fun deleteHabit(habit: Habit) {
        AlertDialog.Builder(requireContext())
            .setTitle("Delete Habit")
            .setMessage(getString(R.string.delete_habit_message, habit.name))
            .setPositiveButton("Delete") { _, _ ->
                habitViewModel.deleteHabit(habit.id)
                Toast.makeText(context, getString(R.string.habit_deleted), Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}