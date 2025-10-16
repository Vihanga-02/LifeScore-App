package com.example.lifescore.utils

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import android.widget.Toast
import com.example.lifescore.R

/**
 * Utility class for managing battery optimization settings related to reliable background tasks.
 */
object BatteryOptimizationUtil {

    /**
     * Checks if the app is currently ignored by battery optimization (Android 6.0+).
     */
    fun isIgnoringBatteryOptimizations(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager
            return powerManager.isIgnoringBatteryOptimizations(context.packageName)
        }
        // Older versions don't have Doze Mode/strict optimization checks
        return true
    }

    /**
     * Shows a dialog and directs the user to system settings to disable battery optimization.
     * This is crucial for reliable midnight habit resets on many vendor devices (e.g., Samsung, Xiaomi).
     */
    fun promptForBatteryOptimizationExclusion(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !isIgnoringBatteryOptimizations(context)) {
            AlertDialog.Builder(context)
                .setTitle("Fix Midnight Reset Issue")
                .setMessage("Your phone's battery saver feature is blocking the daily habit reset at midnight (00:00).\n\nPlease tap 'Continue' and choose 'All apps' then set ${context.getString(R.string.app_name)} to **'Unrestricted'** or **'Don't optimize'.**")
                .setPositiveButton("Continue to Settings") { dialog, which ->
                    try {
                        val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS)
                        intent.data = Uri.parse("package:" + context.packageName)
                        context.startActivity(intent)
                    } catch (e: Exception) {
                        Toast.makeText(context, "Could not open settings automatically. Please find Battery Optimization settings manually.", Toast.LENGTH_LONG).show()
                    }
                }
                .setNegativeButton("Cancel", null)
                .show()
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Toast.makeText(context, "The daily reset alarm is already set to be reliable.", Toast.LENGTH_SHORT).show()
        }
    }
}
