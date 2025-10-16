package com.example.lifescore.fragments

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.google.android.material.button.MaterialButton
import com.google.android.material.switchmaterial.SwitchMaterial
import com.example.lifescore.R
import com.example.lifescore.receivers.HydrationReceiver
import com.example.lifescore.utils.SharedPrefsManager
import com.example.lifescore.utils.BatteryOptimizationUtil // <-- NEW IMPORT
import com.example.lifescore.utils.DailyResetManager

/**
 * Fragment for app settings and hydration reminders with reliable exact alarm scheduling.
 */
class SettingsFragment : Fragment() {

    private lateinit var switchHydrationReminder: SwitchMaterial
    private lateinit var seekBarInterval: SeekBar
    private lateinit var tvIntervalValue: TextView
    private lateinit var seekBarWaterGoal: SeekBar
    private lateinit var tvWaterGoalValue: TextView
    private lateinit var btnAddWater: MaterialButton
    private lateinit var tvWaterProgress: TextView
    private lateinit var btnFixReset: MaterialButton // <-- NEW VARIABLE
    private lateinit var sharedPrefsManager: SharedPrefsManager

    private var currentWaterConsumed = 0
    private var dailyWaterGoal = 8

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_settings, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Check for daily reset
        val dailyResetManager = DailyResetManager(requireContext())
        dailyResetManager.checkAndResetIfNewDay()

        // Initialize SharedPreferences manager
        sharedPrefsManager = SharedPrefsManager(requireContext())

        // Initialize views
        initializeViews(view)

        // Load saved settings
        loadSettings()

        // Setup listeners
        setupListeners()
    }

    private fun initializeViews(view: View) {
        switchHydrationReminder = view.findViewById(R.id.switch_hydration_reminder)
        seekBarInterval = view.findViewById(R.id.seekbar_interval)
        tvIntervalValue = view.findViewById(R.id.tv_interval_value)
        seekBarWaterGoal = view.findViewById(R.id.seekbar_water_goal)
        tvWaterGoalValue = view.findViewById(R.id.tv_water_goal_value)
        btnAddWater = view.findViewById(R.id.btn_add_water)
        tvWaterProgress = view.findViewById(R.id.tv_water_progress)
        btnFixReset = view.findViewById(R.id.btn_fix_reset_alarm) // <-- NEW INITIALIZATION
    }

    private fun loadSettings() {
        val isEnabled = sharedPrefsManager.isHydrationEnabled()
        val interval = sharedPrefsManager.getHydrationInterval()

        switchHydrationReminder.isChecked = isEnabled
        seekBarInterval.progress = (interval - 30) / 30
        updateIntervalText(interval)

        dailyWaterGoal = sharedPrefsManager.getDailyWaterGoal()
        currentWaterConsumed = sharedPrefsManager.getWaterConsumed()

        seekBarWaterGoal.progress = dailyWaterGoal - 4
        updateWaterGoalText(dailyWaterGoal)
        updateWaterProgress()
    }

    /**
     * Setup event listeners
     */
    private fun setupListeners() {
        // Hydration reminder switch
        switchHydrationReminder.setOnCheckedChangeListener { _, isChecked ->
            val interval = getIntervalFromProgress(seekBarInterval.progress)
            sharedPrefsManager.saveHydrationSettings(interval, isChecked)

            if (isChecked) {
                scheduleHydrationReminders(interval)
                Toast.makeText(context, "Hydration reminders enabled", Toast.LENGTH_SHORT).show()
            } else {
                cancelHydrationReminders()
                Toast.makeText(context, "Hydration reminders disabled", Toast.LENGTH_SHORT).show()
            }
        }

        // Interval seekbar
        seekBarInterval.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                val interval = getIntervalFromProgress(progress)
                updateIntervalText(interval)
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}

            override fun onStopTrackingTouch(seekBar: SeekBar?) {
                val interval = getIntervalFromProgress(seekBar?.progress ?: 0)
                val isEnabled = switchHydrationReminder.isChecked
                sharedPrefsManager.saveHydrationSettings(interval, isEnabled)

                if (isEnabled) {
                    scheduleHydrationReminders(interval)
                }
            }
        })

        // Water goal seekbar
        seekBarWaterGoal.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                dailyWaterGoal = progress + 4 // 4-16 glasses
                updateWaterGoalText(dailyWaterGoal)
                updateWaterProgress()
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}

            override fun onStopTrackingTouch(seekBar: SeekBar?) {
                sharedPrefsManager.saveWaterData(dailyWaterGoal, currentWaterConsumed)
            }
        })

        // Add water button
        btnAddWater.setOnClickListener {
            if (currentWaterConsumed < dailyWaterGoal) {
                currentWaterConsumed++
                sharedPrefsManager.saveWaterData(dailyWaterGoal, currentWaterConsumed)
                updateWaterProgress()

                if (currentWaterConsumed == dailyWaterGoal) {
                    Toast.makeText(context, getString(R.string.goal_achieved), Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(context, getString(R.string.water_logged), Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(context, getString(R.string.goal_already_achieved), Toast.LENGTH_SHORT).show()
            }
        }

        // --- NEW: Fix Battery Optimization Listener ---
        btnFixReset.setOnClickListener {
            context?.let {
                BatteryOptimizationUtil.promptForBatteryOptimizationExclusion(it)
            }
        }
        // --- END NEW LISTENER ---
    }

    private fun getIntervalFromProgress(progress: Int): Int {
        return 30 + (progress * 30) // 30 to 180 minutes
    }

    private fun updateIntervalText(intervalMinutes: Int) {
        val hours = intervalMinutes / 60
        val minutes = intervalMinutes % 60

        tvIntervalValue.text = when {
            hours == 0 -> getString(R.string.every_minutes, minutes)
            minutes == 0 -> getString(R.string.every_hour, hours)
            else -> getString(R.string.every_hour_minutes, hours, minutes)
        }
    }

    private fun updateWaterGoalText(glasses: Int) {
        tvWaterGoalValue.text = getString(R.string.glasses_per_day, glasses)
    }

    private fun updateWaterProgress() {
        val percentage = if (dailyWaterGoal > 0) {
            (currentWaterConsumed * 100) / dailyWaterGoal
        } else 0

        tvWaterProgress.text = getString(R.string.glasses_progress, currentWaterConsumed, dailyWaterGoal, percentage)
    }

    /**
     * Schedule hydration reminders using AlarmManager.
     * This schedules the FIRST exact alarm. The receiver handles repetition.
     */
    private fun scheduleHydrationReminders(intervalMinutes: Int) {
        val alarmManager = requireContext().getSystemService(Context.ALARM_SERVICE) as AlarmManager

        // --- START FIX FOR CRASH/RED LINE ---
        // Check for exact alarm permission on Android 12 (S) and above.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
            Toast.makeText(context, "Please grant 'Exact Alarms' permission in settings to ensure reliable reminders.", Toast.LENGTH_LONG).show()
            // Optional: Direct user to permission setting screen
            val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                data = Uri.fromParts("package", requireContext().packageName, null)
            }
            startActivity(intent)
            return
        }
        // --- END FIX FOR CRASH/RED LINE ---

        // Always cancel any existing alarm before scheduling a new one
        cancelHydrationReminders()

        val intervalMillis = intervalMinutes * 60 * 1000L

        val intent = Intent(context, HydrationReceiver::class.java).apply {
            action = HydrationReceiver.ACTION_HYDRATION_REMINDER
            // CRITICAL: Pass the interval so the receiver knows when to reschedule
            putExtra(HydrationReceiver.EXTRA_INTERVAL_MILLIS, intervalMillis)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val triggerTime = System.currentTimeMillis() + intervalMillis

        // Use setExactAndAllowWhileIdle for reliable scheduling
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerTime,
                pendingIntent
            )
        } else {
            // Fallback for older APIs
            alarmManager.setExact(
                AlarmManager.RTC_WAKEUP,
                triggerTime,
                pendingIntent
            )
        }
    }

    /**
     * Cancel hydration reminders
     */
    private fun cancelHydrationReminders() {
        val alarmManager = requireContext().getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, HydrationReceiver::class.java).apply {
            action = HydrationReceiver.ACTION_HYDRATION_REMINDER
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        alarmManager.cancel(pendingIntent)
    }
}
