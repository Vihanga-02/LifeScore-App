package com.example.lifescore.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.lifescore.MainActivity
import com.example.lifescore.R
import com.example.lifescore.utils.SharedPrefsManager

/**
 * Home-screen widget showing today's habit completion percentage
 */
class HabitWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        // Update all widget instances
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onEnabled(context: Context) {
        // Called when the first widget is created
        super.onEnabled(context)
    }

    override fun onDisabled(context: Context) {
        // Called when the last widget is removed
        super.onDisabled(context)
    }

    companion object {
        /**
         * Update a single widget instance
         */
        fun updateAppWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            try {
                // Get habit completion data
                val sharedPrefsManager = SharedPrefsManager(context)
                val habits = sharedPrefsManager.loadHabits()

                val totalHabits = habits.size
                val completedHabits = habits.count { it.isCompletedToday() }
                val completionPercentage = if (totalHabits > 0) {
                    (completedHabits * 100) / totalHabits
                } else 0

                // Create RemoteViews for widget layout
                val views = RemoteViews(context.packageName, R.layout.widget_habit_completion)

                // Update widget content
                views.setTextViewText(R.id.widget_percentage, "$completionPercentage%")
                views.setTextViewText(R.id.widget_habits_count, "$completedHabits/$totalHabits habits")
                views.setTextViewText(R.id.widget_title, "Today's Progress")

                // Set progress bar
                views.setProgressBar(R.id.widget_progress_bar, 100, completionPercentage, false)

                // Create intent to open main app when widget is clicked
                val intent = Intent(context, MainActivity::class.java)
                val pendingIntent = PendingIntent.getActivity(
                    context, 0, intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                views.setOnClickPendingIntent(R.id.widget_container, pendingIntent)

                // Update the widget
                appWidgetManager.updateAppWidget(appWidgetId, views)
            } catch (e: Exception) {
                e.printStackTrace()
                // Fallback widget with default values
                val views = RemoteViews(context.packageName, R.layout.widget_habit_completion)
                views.setTextViewText(R.id.widget_percentage, "0%")
                views.setTextViewText(R.id.widget_habits_count, "0/0 habits")
                views.setTextViewText(R.id.widget_title, "LifeScore")
                appWidgetManager.updateAppWidget(appWidgetId, views)
            }
        }

        /**
         * Update all widget instances (call this from your app when habits change)
         */
        fun updateAllWidgets(context: Context) {
            try {
                val appWidgetManager = AppWidgetManager.getInstance(context)
                val appWidgetIds = appWidgetManager.getAppWidgetIds(
                    android.content.ComponentName(context, HabitWidgetProvider::class.java)
                )

                for (appWidgetId in appWidgetIds) {
                    updateAppWidget(context, appWidgetManager, appWidgetId)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}