package com.example.lifescore

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.example.lifescore.fragments.HomeFragment
import com.example.lifescore.fragments.HabitsFragment
import com.example.lifescore.fragments.MoodJournalFragment
import com.example.lifescore.fragments.SettingsFragment
import com.example.lifescore.utils.NotificationHelper
import com.example.lifescore.utils.DailyResetManager

/**
 * Main Activity that hosts all fragments and manages bottom navigation
 * Enhanced with Home tab as default screen
 */
class MainActivity : AppCompatActivity() {

    private lateinit var bottomNavigation: BottomNavigationView
    private lateinit var notificationHelper: NotificationHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Check for daily reset on app start
        val dailyResetManager = DailyResetManager(this)
        dailyResetManager.checkAndResetIfNewDay()

        // Hide action bar for modern look
        supportActionBar?.hide()

        // Initialize notification helper
        notificationHelper = NotificationHelper(this)
        notificationHelper.createNotificationChannel()

        // Setup bottom navigation
        setupBottomNavigation()

        // Load default fragment (Home)
        if (savedInstanceState == null) {
            loadFragment(HomeFragment())
        }
    }

    /**
     * Setup bottom navigation with fragment switching
     */
    private fun setupBottomNavigation() {
        bottomNavigation = findViewById(R.id.bottom_navigation)

        bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    loadFragment(HomeFragment())
                    true
                }
                R.id.nav_habits -> {
                    loadFragment(HabitsFragment())
                    true
                }
                R.id.nav_mood -> {
                    loadFragment(MoodJournalFragment())
                    true
                }
                R.id.nav_settings -> {
                    loadFragment(SettingsFragment())
                    true
                }
                else -> false
            }
        }
    }

    /**
     * Load fragment into container with smooth transition
     */
    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .setCustomAnimations(
                android.R.anim.fade_in,
                android.R.anim.fade_out
            )
            .replace(R.id.fragment_container, fragment)
            .commit()
    }
}