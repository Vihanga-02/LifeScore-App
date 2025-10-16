package com.example.lifescore.fragments

import android.animation.ObjectAnimator // Import for progress animation
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar // Changed import to standard ProgressBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
// Removed: import com.mikhaellopez.circularprogressbar.CircularProgressBar
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.example.lifescore.R
import com.example.lifescore.adapters.HomeHabitAdapter
import com.example.lifescore.models.MoodEntry
import com.example.lifescore.viewmodels.HabitViewModel
import com.example.lifescore.viewmodels.MoodViewModel
import com.example.lifescore.utils.DailyResetManager
import java.text.SimpleDateFormat
import java.util.*

/**
 * Home fragment displaying app summary and dashboard
 */
class HomeFragment : Fragment() {

    private lateinit var habitViewModel: HabitViewModel
    private lateinit var moodViewModel: MoodViewModel
    private lateinit var homeHabitAdapter: HomeHabitAdapter

    // Views
    private lateinit var tvWelcome: TextView
    private lateinit var tvTotalHabits: TextView
    private lateinit var tvCompletedHabits: TextView
    private lateinit var tvMoodEntries: TextView
    private lateinit var circularProgress: ProgressBar // Changed class type to ProgressBar
    private lateinit var tvProgressPercentageMain: TextView // Added TextView for percentage text
    private lateinit var moodChart: LineChart
    private lateinit var recyclerHabits: RecyclerView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Now using the updated fragment_home.xml layout
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Check for daily reset
        val dailyResetManager = DailyResetManager(requireContext())
        dailyResetManager.checkAndResetIfNewDay()

        // Initialize ViewModels
        habitViewModel = ViewModelProvider(this)[HabitViewModel::class.java]
        moodViewModel = ViewModelProvider(this)[MoodViewModel::class.java]

        // Initialize views
        initializeViews(view)

        // Setup RecyclerView
        setupRecyclerView()

        // Setup chart
        setupMoodChart()

        // Observe data changes
        observeData()

        // Load data
        loadData()
    }

    /**
     * Initialize all views
     */
    private fun initializeViews(view: View) {
        tvWelcome = view.findViewById(R.id.tv_welcome)
        tvTotalHabits = view.findViewById(R.id.tv_total_habits)
        tvCompletedHabits = view.findViewById(R.id.tv_completed_habits)
        tvMoodEntries = view.findViewById(R.id.tv_mood_entries)
        circularProgress = view.findViewById(R.id.circular_progress) // Finding the standard ProgressBar
        tvProgressPercentageMain = view.findViewById(R.id.tv_progress_percentage_main) // Finding the new TextView
        moodChart = view.findViewById(R.id.mood_chart)
        recyclerHabits = view.findViewById(R.id.recycler_home_habits)

        // Set welcome message with current time
        val currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val greeting = when (currentHour) {
            in 5..11 -> "Good Morning!"
            in 12..16 -> "Good Afternoon!"
            in 17..20 -> "Good Evening!"
            else -> "Good Night!"
        }
        tvWelcome.text = greeting
    }

    /**
     * Setup RecyclerView for today's habits
     */
    private fun setupRecyclerView() {
        // HomeHabitAdapter is assumed to be updated to use standard ProgressBar
        homeHabitAdapter = HomeHabitAdapter(emptyList())
        recyclerHabits.apply {
            layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
            adapter = homeHabitAdapter
        }
    }

    /**
     * Setup mood trend chart
     */
    private fun setupMoodChart() {
        moodChart.apply {
            description.isEnabled = false
            setTouchEnabled(true)
            isDragEnabled = true
            setScaleEnabled(true)
            setPinchZoom(true)
            setBackgroundColor(Color.TRANSPARENT)

            // Customize X axis
            xAxis.apply {
                position = XAxis.XAxisPosition.BOTTOM
                setDrawGridLines(false)
                granularity = 1f
                textColor = Color.GRAY
                textSize = 10f
            }

            // Customize Y axis
            axisLeft.apply {
                setDrawGridLines(true)
                axisMinimum = 0f
                axisMaximum = 10f
                textColor = Color.GRAY
                textSize = 10f
            }

            axisRight.isEnabled = false
            legend.isEnabled = false
        }
    }

    /**
     * Observe data changes from ViewModels
     */
    private fun observeData() {
        habitViewModel.habits.observe(viewLifecycleOwner) { habits ->
            updateHabitStats(habits)
            homeHabitAdapter.updateHabits(habits)
        }

        moodViewModel.moodEntries.observe(viewLifecycleOwner) { moods ->
            updateMoodStats(moods)
            updateMoodChart(moods)
        }
    }

    /**
     * Load data from ViewModels
     */
    private fun loadData() {
        habitViewModel.loadHabits()
        moodViewModel.loadMoodEntries()
    }

    /**
     * Update habit statistics
     */
    private fun updateHabitStats(habits: List<com.example.lifescore.models.Habit>) {
        val totalHabits = habits.size
        val completedHabits = habits.count { it.isCompletedToday() }

        // CHANGE: Get the calculated percentage from the ViewModel, which now has the fix.
        val completionPercentage = habitViewModel.getTodayCompletionPercentage()

        tvTotalHabits.text = totalHabits.toString()
        tvCompletedHabits.text = completedHabits.toString()

        // Update the percentage text view
        tvProgressPercentageMain.text = "$completionPercentage%"

        // Update circular progress using standard ProgressBar methods
        circularProgress.max = 100
        val animation = ObjectAnimator.ofInt(circularProgress, "progress", 0, completionPercentage)
        animation.duration = 1000
        animation.start()
    }

    /**
     * Update mood statistics
     */
    private fun updateMoodStats(moods: List<MoodEntry>) {
        tvMoodEntries.text = moods.size.toString()
    }

    /**
     * Update mood trend chart with last 7 days data
     */
    private fun updateMoodChart(moods: List<MoodEntry>) {
        val last7Days = getLast7Days()
        val entries = mutableListOf<Entry>()
        val labels = mutableListOf<String>()

        last7Days.forEachIndexed { index, date ->
            val dayMoods = moods.filter { it.date == date }
            val averageMood = if (dayMoods.isNotEmpty()) {
                dayMoods.map { getMoodValue(it.moodName) }.average().toFloat()
            } else {
                5f // Neutral mood if no entries
            }

            entries.add(Entry(index.toFloat(), averageMood))
            labels.add(getShortDayName(date))
        }

        val dataSet = LineDataSet(entries, "Mood Trend").apply {
            color = Color.parseColor("#6366F1")
            setCircleColor(Color.parseColor("#6366F1"))
            lineWidth = 3f
            circleRadius = 5f
            setDrawCircleHole(false)
            valueTextSize = 0f
            setDrawFilled(true)
            fillColor = Color.parseColor("#A5B4FC")
            fillAlpha = 50
        }

        val lineData = LineData(dataSet)
        moodChart.data = lineData
        moodChart.xAxis.valueFormatter = IndexAxisValueFormatter(labels)
        moodChart.invalidate()
    }

    /**
     * Get last 7 days as formatted strings
     */
    private fun getLast7Days(): List<String> {
        val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
        val calendar = Calendar.getInstance()
        val days = mutableListOf<String>()

        for (i in 6 downTo 0) {
            calendar.time = Date()
            calendar.add(Calendar.DAY_OF_YEAR, -i)
            days.add(dateFormat.format(calendar.time))
        }

        return days
    }

    /**
     * Get short day name from date string
     */
    private fun getShortDayName(dateString: String): String {
        return try {
            val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
            val date = dateFormat.parse(dateString)
            val dayFormat = SimpleDateFormat("EEE", Locale.getDefault())
            dayFormat.format(date ?: Date())
        } catch (e: Exception) {
            "Day"
        }
    }

    /**
     * Convert mood name to numeric value for chart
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

    override fun onResume() {
        super.onResume()
        // Refresh data when fragment becomes visible
        loadData()
    }
}
